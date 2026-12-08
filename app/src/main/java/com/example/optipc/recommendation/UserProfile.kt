package com.example.optipc.recommendation

import com.example.optipc.survey.SurveyData

// Perfil del usuario: las respuestas de la encuesta ya "traducidas" a datos que el motor
// puede comparar con números (en la encuesta solo se guardan ids como "b2" o "ram16").
data class UserProfile(
    val budget: PriceRange,     // Rango de presupuesto elegido.
    val use: UseCase,           // Para qué la usará.
    val level: Int,             // Nivel de exigencia dentro de ese uso (1, 2 o 3).
    val ramGb: Int,             // RAM mínima buscada.
    val storageGb: Int,         // Almacenamiento mínimo buscado.
    val type: DeviceType?,      // Laptop o escritorio; null = le da igual.
    val useLabel: String,       // Texto del uso elegido (para mostrar en las razones).
    val levelLabel: String      // Texto del nivel elegido (para mostrar en las razones).
) {
    companion object {

        // Convierte las respuestas de la encuesta en un UserProfile.
        // Devuelve null si falta alguna respuesta obligatoria o trae un id desconocido.
        fun from(answers: Map<String, Set<String>>): UserProfile? {

            // Atajo: la respuesta de una pregunta de opción única (la primera y única elegida).
            fun one(questionId: String): String? = answers[questionId].orEmpty().firstOrNull()

            // Paso 1: presupuesto. Los ids deben coincidir con los de SurveyData.
            val budget = when (one("presupuesto")) {
                "b1" -> PriceRange(0, 10_000)
                "b2" -> PriceRange(10_000, 20_000)
                "b3" -> PriceRange(20_000, 35_000)
                "b4" -> PriceRange(35_000, null) // null = sin tope.
                else -> return null
            }

            // Paso 2: uso principal.
            val use = when (one("uso")) {
                "escuela" -> UseCase.ESCUELA
                "gaming" -> UseCase.GAMING
                "diseno" -> UseCase.DISENO
                "streaming" -> UseCase.STREAMING
                else -> return null
            }

            // Paso 3: nivel. Los ids terminan en el número de nivel ("esc_2", "jue_3"...),
            // así que se toma lo que va después del "_" y se convierte a número.
            val level = one("rendimiento")?.substringAfter("_")?.toIntOrNull() ?: return null

            // Paso 4: RAM mínima.
            val ramGb = when (one("ram")) {
                "ram8" -> 8
                "ram16" -> 16
                "ram32" -> 32
                else -> return null
            }

            // Paso 5: almacenamiento mínimo (1 TB = 1024 GB).
            val storageGb = when (one("almacenamiento")) {
                "s256" -> 256
                "s512" -> 512
                "s1tb" -> 1024
                "s2tb" -> 2048
                else -> return null
            }

            // Paso 6: tipo de equipo. "cualquiera" (Me da igual) se guarda como null.
            val type = when (one("tipo")) {
                "laptop" -> DeviceType.LAPTOP
                "escritorio" -> DeviceType.DESKTOP
                else -> null
            }

            return UserProfile(
                budget = budget,
                use = use,
                level = level,
                ramGb = ramGb,
                storageGb = storageGb,
                type = type,
                // Textos legibles tomados de la encuesta, para armar las razones.
                useLabel = SurveyData.chosenLabels("uso", answers).firstOrNull().orEmpty(),
                levelLabel = SurveyData.chosenLabels("rendimiento", answers).firstOrNull().orEmpty()
            )
        }
    }
}
