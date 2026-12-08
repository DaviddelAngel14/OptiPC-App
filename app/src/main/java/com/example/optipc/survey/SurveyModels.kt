package com.example.optipc.survey

// Una opción que el usuario puede tocar dentro de una pregunta.
data class SurveyOption(
    val id: String,                  // Identificador interno (es lo que se guarda como respuesta).
    val label: String,               // Texto grande visible en la tarjeta.
    val description: String? = null  // Texto pequeño opcional debajo (null = no se muestra).
)

// Una pregunta completa de la encuesta (un paso).
data class SurveyQuestion(
    val id: String,                    // Identificador de la pregunta (clave de la respuesta).
    val title: String,                 // Pregunta que se muestra en grande.
    val subtitle: String,              // Instrucción corta debajo de la pregunta.
    val options: List<SurveyOption> = emptyList(), // Opciones fijas (las que no dependen de otra pregunta).
    val multiple: Boolean = false,     // true = se pueden elegir varias; false = solo una.
    val required: Boolean = true,      // true = hay que contestar para poder avanzar.

    // --- Preguntas que CAMBIAN según una respuesta anterior ---
    // dependsOn: id de la pregunta de la que depende (null = es una pregunta normal).
    val dependsOn: String? = null,
    // optionsByAnswer: para cada opción elegida en la pregunta anterior, la lista de opciones
    // que se mostrará aquí. Clave = id de la opción elegida antes (ej. "gaming").
    val optionsByAnswer: Map<String, List<SurveyOption>> = emptyMap()
)

// Contiene las 6 preguntas. Para cambiar la encuesta SOLO se edita esta lista:
// la pantalla y el ViewModel se adaptan solos al número de preguntas.
object SurveyData {

    // Devuelve las opciones que se deben mostrar para una pregunta, tomando en cuenta
    // lo que el usuario ya contestó:
    //  - Pregunta normal: sus opciones fijas.
    //  - Pregunta dependiente: las opciones que corresponden a la respuesta de la pregunta padre.
    fun optionsFor(question: SurveyQuestion, answers: Map<String, Set<String>>): List<SurveyOption> {
        // Si no depende de nadie, se usan sus opciones fijas.
        val parentId = question.dependsOn ?: return question.options
        // Respuesta elegida en la pregunta padre (como es de opción única, hay una sola).
        val parentAnswer = answers[parentId].orEmpty().firstOrNull() ?: return emptyList()
        // Opciones que le tocan a esa respuesta (lista vacía si no hay ninguna definida).
        return question.optionsByAnswer[parentAnswer].orEmpty()
    }

    // Devuelve los TEXTOS (labels) de las opciones que el usuario eligió en una pregunta.
    // Se usa para mostrar frases legibles en las recomendaciones (ej. "Calidad alta").
    fun chosenLabels(questionId: String, answers: Map<String, Set<String>>): List<String> {
        val question = questions.first { it.id == questionId }
        val chosen = answers[questionId].orEmpty()
        return optionsFor(question, answers).filter { it.id in chosen }.map { it.label }
    }

    val questions = listOf(

        // Paso 1: presupuesto (una sola opción). Los "\$" son para escribir el símbolo $ en Kotlin.
        SurveyQuestion(
            id = "presupuesto",
            title = "¿Cuál es tu presupuesto?",
            subtitle = "Elige el rango aproximado para tu computadora.",
            options = listOf(
                SurveyOption("b1", "Hasta \$10,000 MXN"),
                SurveyOption("b2", "\$10,000 – \$20,000 MXN"),
                SurveyOption("b3", "\$20,000 – \$35,000 MXN"),
                SurveyOption("b4", "Más de \$35,000 MXN")
            )
        ),

        // Paso 2: uso principal. Ahora es de UNA sola opción y con lenguaje sencillo,
        // pensado para personas que no saben nada de computadoras.
        // IMPORTANTE: los ids ("escuela", "gaming", "diseno", "streaming") son las llaves
        // que usa el paso 3 en optionsByAnswer. Si los cambias aquí, cámbialos también allá.
        SurveyQuestion(
            id = "uso",
            title = "¿Para qué usarás tu computadora?",
            subtitle = "Elige lo que más se parezca a tu caso.",
            options = listOf(
                SurveyOption("escuela", "Escuela", "Tareas, clases en línea, internet y documentos"),
                SurveyOption("gaming", "Videojuegos pesados", "Juegos modernos con buenos gráficos"),
                SurveyOption("diseno", "Diseño", "Editar fotos y videos, ilustración o 3D"),
                SurveyOption("streaming", "Streaming", "Transmitir en vivo o crear contenido")
            )
        ),

        // Paso 3: rendimiento esperado PERSONALIZADO. No tiene opciones fijas: depende de lo
        // que se eligió en el paso 2 ("uso") y muestra 3 niveles con ejemplos de cada área.
        SurveyQuestion(
            id = "rendimiento",
            title = "¿Qué tanto la vas a exigir?",
            subtitle = "Elige el nivel que más se parezca a lo que harás.",
            dependsOn = "uso",
            optionsByAnswer = mapOf(

                // Si en el paso 2 eligió "Escuela":
                "escuela" to listOf(
                    SurveyOption("esc_1", "Lo básico", "Word, PowerPoint, internet y clases en línea"),
                    SurveyOption("esc_2", "Intermedio", "Lo anterior + muchas pestañas, Excel y videollamadas"),
                    SurveyOption("esc_3", "Carrera técnica", "Programación, AutoCAD, simuladores o máquinas virtuales")
                ),

                // Si eligió "Videojuegos pesados":
                "gaming" to listOf(
                    SurveyOption("jue_1", "Calidad media", "Juegos recientes con gráficos medios en pantalla Full HD"),
                    SurveyOption("jue_2", "Calidad alta", "Gráficos altos y muy fluidos (60 cuadros por segundo)"),
                    SurveyOption("jue_3", "Máxima calidad", "Gráficos al máximo, alta fluidez o resolución 2K/4K")
                ),

                // Si eligió "Diseño":
                "diseno" to listOf(
                    SurveyOption("dis_1", "Diseño gráfico y fotos", "Photoshop, Illustrator, Canva"),
                    SurveyOption("dis_2", "Edición de video", "Premiere, DaVinci Resolve, videos en Full HD"),
                    SurveyOption("dis_3", "3D y video 4K", "Blender, animación, renders y video en 4K")
                ),

                // Si eligió "Streaming":
                "streaming" to listOf(
                    SurveyOption("str_1", "Casual", "Transmitir charlas o juegos ligeros de vez en cuando"),
                    SurveyOption("str_2", "Frecuente", "Transmitir tus juegos con buena calidad y sin lag"),
                    SurveyOption("str_3", "Profesional", "Transmitir a alta calidad con varias cámaras, escenas y efectos")
                )
            )
        ),

        // Paso 4: multitarea (se traduce a la cantidad de RAM).
        SurveyQuestion(
            id = "ram",
            title = "¿Cuánta multitarea necesitas?",
            subtitle = "Esto define la memoria RAM recomendada.",
            options = listOf(
                SurveyOption("ram8", "Poca", "Alrededor de 8 GB"),
                SurveyOption("ram16", "Normal", "Alrededor de 16 GB"),
                SurveyOption("ram32", "Mucha", "32 GB o más")
            )
        ),

        // Paso 5: almacenamiento.
        SurveyQuestion(
            id = "almacenamiento",
            title = "¿Cuánto almacenamiento quieres?",
            subtitle = "Considera tus juegos, archivos y proyectos.",
            options = listOf(
                SurveyOption("s256", "256 GB SSD"),
                SurveyOption("s512", "512 GB SSD"),
                SurveyOption("s1tb", "1 TB"),
                SurveyOption("s2tb", "2 TB o más")
            )
        ),

        // Paso 6: tipo de equipo (reemplaza a la pregunta de procesador).
        // "Me da igual" permite que el motor de recomendación muestre ambos tipos.
        SurveyQuestion(
            id = "tipo",
            title = "¿Prefieres laptop o computadora de escritorio?",
            subtitle = "Si no estás seguro, elige \"Me da igual\".",
            options = listOf(
                SurveyOption("laptop", "Laptop", "La llevas a todos lados"),
                SurveyOption("escritorio", "Computadora de escritorio", "Más potencia por tu dinero y fácil de mejorar"),
                SurveyOption("cualquiera", "Me da igual")
            )
        )
    )
}
