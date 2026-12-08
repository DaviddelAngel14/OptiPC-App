package com.example.optipc.data

import com.example.optipc.recommendation.UseCase

// Estima el nivel MÁXIMO (0 a 3) que un equipo soporta en cada uso, a partir de su
// procesador, tarjeta gráfica y RAM. Sigue los mismos criterios con los que se
// calificó el catálogo local, así los equipos en vivo y los del catálogo son comparables.
object CapacityEstimator {

    fun estimate(s: ParsedSpecs, ramGb: Int): Map<UseCase, Int> {
        val dedicated = s.gpuTier > 0
        val ramBonus = when {
            ramGb >= 32 -> 2
            ramGb >= 16 -> 1
            else -> 0
        }

        // Escuela: basta un procesador decente; la RAM y una GPU dedicada ayudan.
        val escuela = (maxOf(s.cpuTier, 1) + (if (ramGb >= 16) 1 else 0) + (if (dedicated) 1 else 0)).coerceIn(1, 3)

        // Videojuegos: depende casi por completo de la GPU dedicada.
        val juegos = if (!dedicated) 0 else minOf(s.gpuTier, if (s.cpuTier <= 1) 1 else 3)

        // Diseño y streaming: suma de procesador + GPU + RAM.
        val power = s.cpuTier + s.gpuTier + ramBonus
        val diseno = levelFromPower(power)
        // Sin GPU dedicada (y sin chip Apple) el streaming no pasa de nivel básico.
        val streamingRaw = levelFromPower(power)
        val streaming = if (!dedicated) minOf(streamingRaw, 1) else streamingRaw

        return mapOf(
            UseCase.ESCUELA to escuela,
            UseCase.GAMING to juegos,
            UseCase.DISENO to diseno,
            UseCase.STREAMING to streaming
        )
    }

    private fun levelFromPower(p: Int) = when {
        p >= 7 -> 3
        p >= 4 -> 2
        p >= 2 -> 1
        else -> 0
    }
}
