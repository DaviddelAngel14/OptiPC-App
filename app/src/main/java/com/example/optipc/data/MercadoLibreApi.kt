package com.example.optipc.data

import com.example.optipc.BuildConfig
import com.example.optipc.recommendation.DeviceType
import com.example.optipc.recommendation.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

// Cliente de la API de Mercado Libre México (sitio "MLM").
//
// NOTA IMPORTANTE: desde 2025 la búsqueda pública devuelve 403 si no va autenticada.
// Hay que registrar una app en https://developers.mercadolibre.com.mx y poner su
// ML_CLIENT_ID y ML_CLIENT_SECRET en local.properties (ver README_RECOMENDACIONES.md).
// Sin credenciales, isConfigured es false y la app usa solo el catálogo local.
object MercadoLibreApi {

    private const val BASE = "https://api.mercadolibre.com"
    private const val SITE = "MLM"
    private const val NEW_CONDITION = "2230284" // Valor del filtro ITEM_CONDITION = "Nuevo".

    val isConfigured: Boolean
        get() = BuildConfig.ML_CLIENT_ID.isNotBlank() && BuildConfig.ML_CLIENT_SECRET.isNotBlank()

    // Token en memoria (dura ~6 horas); se renueva solo cuando expira.
    @Volatile private var token: String? = null
    @Volatile private var tokenExpiresAt = 0L

    // Palabras que delatan accesorios, refacciones o equipos que no son computadoras.
    private val junkWords = Regex(
        """funda|mochila|cargador|bater[ií]a|pantalla de repuesto|teclado para|base para|soporte|""" +
            """adaptador|cable|mouse|monitor|tablet|ipad|impresora|refacci|repuesto|dock|""" +
            """disco duro|memoria ram para|kit de|stickers?|skin|protector|reacondicionad|usad[oa]""",
        RegexOption.IGNORE_CASE
    )

    // Busca equipos de un tipo dentro de un presupuesto máximo y los convierte en Product.
    // Lanza excepción si la red o la autenticación fallan (el repositorio la atrapa).
    suspend fun search(type: DeviceType, query: String, maxPrice: Int?): List<Product> =
        withContext(Dispatchers.IO) {
            val params = buildString {
                append("q=").append(URLEncoder.encode(query, "UTF-8"))
                append("&limit=40")
                append("&ITEM_CONDITION=").append(NEW_CONDITION)
                if (maxPrice != null) append("&price=2500-").append(maxPrice)
            }
            val json = get("$BASE/sites/$SITE/search?$params")
            val results = json.optJSONArray("results") ?: return@withContext emptyList()

            buildList {
                for (i in 0 until results.length()) {
                    toProduct(results.getJSONObject(i), type)?.let { add(it) }
                }
            }
        }

    // Convierte UNA publicación en un Product. Devuelve null si no es una computadora
    // válida o si no se pudieron leer sus especificaciones con seguridad.
    private fun toProduct(item: JSONObject, type: DeviceType): Product? {
        val title = item.optString("title")
        val price = item.optDouble("price", 0.0).toInt()
        val link = item.optString("permalink")
        if (title.isBlank() || price <= 0 || link.isBlank()) return null
        if (item.optString("currency_id", "MXN") != "MXN") return null
        if (junkWords.containsMatchIn(title)) return null
        if (item.optInt("available_quantity", 1) <= 0) return null

        // Atributos de la publicación (marca, procesador, RAM...) como texto adicional.
        val attrs = item.optJSONArray("attributes")
        val attrMap = mutableMapOf<String, String>()
        val attrText = StringBuilder()
        if (attrs != null) for (i in 0 until attrs.length()) {
            val a = attrs.getJSONObject(i)
            val value = a.optString("value_name")
            if (value.isNotBlank() && value != "null") {
                attrMap[a.optString("id")] = value
                attrText.append(' ').append(value)
            }
        }

        val specs = SpecParser.parse(
            text = "$title $attrText",
            ramAttr = attrMap["RAM_MEMORY"] ?: attrMap["MEMORY_RAM_SIZE"],
            storageAttr = attrMap["SSD_DATA_STORAGE_CAPACITY"] ?: attrMap["TOTAL_STORAGE_CAPACITY"]
        )
        // Sin procesador, RAM o almacenamiento confiables no se recomienda (no inventamos datos).
        val ram = specs.ramGb ?: return null
        val storage = specs.storageGb ?: return null
        val cpu = specs.cpu ?: return null

        return Product(
            id = "ml_" + item.optString("id"),
            name = title.take(90),
            type = type,
            price = price,
            store = "Mercado Libre",
            url = link,
            cpu = cpu,
            gpu = specs.gpu ?: if (specs.isApple) "GPU integrada del chip Apple" else "Gráficos integrados",
            ramGb = ram,
            storageLabel = if (storage >= 1024 && storage % 1024 == 0) "${storage / 1024} TB" else "$storage GB",
            storageGb = storage,
            capacity = CapacityEstimator.estimate(specs, ram),
            isLive = true
        )
    }

    // ---------- HTTP ----------

    private fun get(url: String): JSONObject {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer ${accessToken()}")
        }
        try {
            val code = conn.responseCode
            if (code == 401) token = null // Forzar nuevo token en el siguiente intento.
            if (code !in 200..299) throw java.io.IOException("Mercado Libre respondió HTTP $code")
            return JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        } finally {
            conn.disconnect()
        }
    }

    // Obtiene (o reutiliza) un token con el flujo "client_credentials".
    private fun accessToken(): String {
        val now = System.currentTimeMillis()
        token?.let { if (now < tokenExpiresAt) return it }

        val conn = (URL("$BASE/oauth/token").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 8_000
            readTimeout = 10_000
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val body = "grant_type=client_credentials" +
                "&client_id=" + URLEncoder.encode(BuildConfig.ML_CLIENT_ID, "UTF-8") +
                "&client_secret=" + URLEncoder.encode(BuildConfig.ML_CLIENT_SECRET, "UTF-8")
            conn.outputStream.use { it.write(body.toByteArray()) }
            if (conn.responseCode !in 200..299) throw java.io.IOException("No se pudo autenticar (HTTP ${conn.responseCode})")
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val t = json.getString("access_token")
            token = t
            // Se renueva 5 minutos antes de que expire.
            tokenExpiresAt = now + (json.optLong("expires_in", 10_800) - 300) * 1000
            return t
        } finally {
            conn.disconnect()
        }
    }
}
