package com.example.optipc.data

import java.util.Locale

// Especificaciones que se pudieron leer del título/atributos de una publicación.
data class ParsedSpecs(
    val cpu: String?,        // Ej. "Intel Core i5-13420H". null = no se reconoció.
    val gpu: String?,        // Ej. "NVIDIA GeForce RTX 5060". null = gráficos integrados.
    val ramGb: Int?,
    val storageGb: Int?,
    val cpuTier: Int,        // 0 = desconocido, 1 = básico, 2 = medio, 3 = alto.
    val gpuTier: Int,        // 0 = integrada, 1 = entrada, 2 = media, 3 = alta.
    val isApple: Boolean
)

// Lee las especificaciones de un texto libre (título de la publicación + atributos).
// Es una heurística: si no está seguro de un dato lo deja en null, y el repositorio
// DESCARTA esa publicación en lugar de inventar especificaciones.
object SpecParser {

    private val cpuRegexes = listOf(
        Regex("""apple\s+m([1-5])(\s+(pro|max))?""", RegexOption.IGNORE_CASE),
        Regex("""core\s+ultra\s+[3579](\s+\d{3}\w?)?""", RegexOption.IGNORE_CASE),
        Regex("""(intel\s+)?core\s+i[3579][-\s]?\d{4,5}\w{0,2}""", RegexOption.IGNORE_CASE),
        Regex("""(intel\s+)?core\s+i[3579]""", RegexOption.IGNORE_CASE),
        Regex("""ryzen\s+[3579](\s+(pro\s+)?\d{4}\w{0,2})?""", RegexOption.IGNORE_CASE),
        Regex("""snapdragon\s+x\w*""", RegexOption.IGNORE_CASE),
        Regex("""\b(celeron|pentium|athlon)\b\s*\w*""", RegexOption.IGNORE_CASE),
        Regex("""\bm([1-5])\b""", RegexOption.IGNORE_CASE) // "MacBook Air M4" sin la palabra Apple.
    )

    private val nvidiaRegex = Regex("""(rtx|gtx)\s*(\d{3,4})(\s*(ti|super)\b)?""", RegexOption.IGNORE_CASE)
    private val amdGpuRegex = Regex("""\brx\s*(\d{4})(\s*(xt|gre))?""", RegexOption.IGNORE_CASE)

    private val sizeRegex = Regex("""(\d{1,4})\s?(gb|tb)\b""", RegexOption.IGNORE_CASE)

    fun parse(text: String, ramAttr: String? = null, storageAttr: String? = null): ParsedSpecs {
        val t = text.replace(Regex("""\s+"""), " ")

        // ---------- CPU ----------
        val cpuMatch = cpuRegexes.firstNotNullOfOrNull { it.find(t) }?.value?.trim()
        val cpu = cpuMatch?.let { normalizeCpu(it) }
        val lower = (cpu ?: "").lowercase(Locale.ROOT)
        val isApple = lower.startsWith("apple") || t.contains("macbook", ignoreCase = true)

        // ---------- GPU ----------
        val gpu = parseGpu(t)

        // ---------- RAM y almacenamiento ----------
        val (ram, storage) = parseMemory(t, ramAttr, storageAttr)

        return ParsedSpecs(
            cpu = if (isApple && cpu != null && !lower.startsWith("apple")) "Apple $cpu" else cpu,
            gpu = gpu?.first,
            ramGb = ram,
            storageGb = storage,
            cpuTier = cpuTier(lower, isApple),
            gpuTier = gpu?.second ?: 0,
            isApple = isApple
        )
    }

    private fun normalizeCpu(raw: String): String {
        val s = raw.trim()
        return when {
            s.startsWith("core i", true) -> "Intel $s"
            s.startsWith("core ultra", true) -> "Intel $s"
            s.startsWith("ryzen", true) -> "AMD $s"
            else -> s
        }
    }

    private fun cpuTier(lower: String, isApple: Boolean): Int = when {
        lower.isBlank() && !isApple -> 0
        isApple -> {
            val gen = Regex("""m(\d)""").find(lower)?.groupValues?.get(1)?.toIntOrNull() ?: 1
            if (lower.contains("pro") || lower.contains("max") || gen >= 3) 3 else 2
        }
        Regex("""i9|ryzen\s*9|ultra\s*9|i7|ryzen\s*7|ultra\s*7""").containsMatchIn(lower) -> 3
        Regex("""i5|ryzen\s*5|ultra\s*5|snapdragon""").containsMatchIn(lower) -> 2
        else -> 1 // i3, Ryzen 3, Celeron, Pentium, Athlon...
    }

    // Devuelve (nombre, nivel) o null si solo tiene gráficos integrados.
    private fun parseGpu(t: String): Pair<String, Int>? {
        nvidiaRegex.find(t)?.let { m ->
            val family = m.groupValues[1].uppercase(Locale.ROOT)
            val num = m.groupValues[2].toInt()
            val suffix = m.groupValues[4].lowercase(Locale.ROOT)
            val series = num % 1000                    // 5060 -> 60, 3050 -> 50, 1650 -> 650.
            val tier = when {
                family == "GTX" -> 1                  // GTX: siempre gama de entrada hoy
                series < 60 -> 1                       // x050
                series < 70 -> if (suffix == "ti") 3 else 2 // x060 (Ti sube de nivel)
                else -> 3                              // x070 o más
            }
            val name = "NVIDIA GeForce $family $num" + if (suffix.isNotEmpty()) " ${suffix.replaceFirstChar { it.uppercase() }}" else ""
            return name to tier
        }
        amdGpuRegex.find(t)?.let { m ->
            val num = m.groupValues[1].toInt()
            val tier = when {
                num % 1000 < 700 && num % 100 < 60 -> 1
                num % 1000 < 700 -> 2
                else -> 3
            }
            return "AMD Radeon RX $num${m.groupValues[2].uppercase(Locale.ROOT)}" to tier
        }
        return null
    }

    // Clasifica los "NN GB / NN TB" del texto en RAM y almacenamiento.
    private fun parseMemory(t: String, ramAttr: String?, storageAttr: String?): Pair<Int?, Int?> {
        fun toGb(s: String?): Int? {
            val m = s?.let { sizeRegex.find(it) } ?: return null
            val n = m.groupValues[1].toInt()
            return if (m.groupValues[2].equals("tb", true)) n * 1024 else n
        }
        var ram = toGb(ramAttr)
        var storage = toGb(storageAttr)

        val found = sizeRegex.findAll(t).map { m ->
            val n = m.groupValues[1].toInt()
            val gb = if (m.groupValues[2].equals("tb", true)) n * 1024 else n
            // Solo importan las palabras PEGADAS al número ("16GB RAM", "SSD 512GB"), no las de más lejos.
            val after = t.substring(m.range.last + 1, minOf(t.length, m.range.last + 14)).lowercase(Locale.ROOT)
            val before = t.substring(maxOf(0, m.range.first - 14), m.range.first).lowercase(Locale.ROOT)
            val ramTag = Regex("""^\s*(de\s+)?(ram|ddr|lpddr|memoria)""").containsMatchIn(after) ||
                Regex("""(ram|memoria)[^\d]{0,4}$""").containsMatchIn(before)
            val diskTag = Regex("""^\s*(de\s+)?(ssd|hdd|nvme|emmc|almacenamiento|disco)""").containsMatchIn(after) ||
                Regex("""(ssd|hdd|nvme|almacenamiento|disco)[^\d]{0,4}$""").containsMatchIn(before)
            Triple(gb, Pair(ramTag, diskTag), m.groupValues[2].equals("tb", true))
        }.toList()

        for ((gb, tags, isTb) in found) {
            val (looksRam, looksDisk) = tags
            when {
                looksRam && !looksDisk && ram == null -> ram = gb
                (looksDisk || isTb || gb >= 128) && storage == null -> storage = gb
                !looksDisk && !isTb && gb <= 64 && ram == null -> ram = gb
            }
        }
        // Valores imposibles → se tratan como "no reconocido".
        if (ram != null && ram !in 4..128) ram = null
        if (storage != null && storage < 64) storage = null
        return ram to storage
    }
}
