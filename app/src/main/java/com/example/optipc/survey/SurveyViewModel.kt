package com.example.optipc.survey

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.optipc.data.ProductRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.example.optipc.recommendation.Recommendation
import com.example.optipc.recommendation.RecommendationEngine
import com.example.optipc.recommendation.UserProfile

// El ViewModel guarda el ESTADO de la encuesta (en qué paso va y qué contestó).
// Sobrevive a rotaciones de pantalla, por eso el usuario no pierde su avance.
// Las pantallas solo "leen" este estado y le avisan cuando el usuario toca algo.
class SurveyViewModel : ViewModel() {

    // Lista de preguntas tomada de SurveyData.
    val questions = SurveyData.questions

    // Índice del paso actual (0 = primera pregunta). Al ser estado de Compose, cuando
    // cambia la pantalla se redibuja sola. "private set": solo esta clase puede modificarlo.
    var step by mutableIntStateOf(0)
        private set

    // Respuestas del usuario: clave = id de la pregunta, valor = ids de las opciones elegidas.
    // Ejemplo: {"presupuesto": {"b2"}, "uso": {"gaming"}, "rendimiento": {"jue_2"}}
    // Se usa Map inmutable y se crea uno nuevo en cada cambio para que Compose detecte el cambio.
    var answers by mutableStateOf<Map<String, Set<String>>>(emptyMap())
        private set

    // Perfil del usuario ya traducido a números (se llena al terminar la encuesta).
    var profile by mutableStateOf<UserProfile?>(null)
        private set

    // Recomendaciones calculadas por el motor (las 3 mejores, de mayor a menor compatibilidad).
    var recommendations by mutableStateOf<List<Recommendation>>(emptyList())
        private set

    // true mientras se consultan las tiendas y se calcula (la pantalla de carga espera a que sea false).
    var isLoading by mutableStateOf(false)
        private set

    // Cuántas de las opciones evaluadas vinieron de la tienda en línea (0 = solo catálogo local).
    var liveCount by mutableIntStateOf(0)
        private set

    // Aviso para el usuario si no se pudo consultar la tienda en línea (null = todo bien).
    var sourceNote by mutableStateOf<String?>(null)
        private set

    private var job: Job? = null

    // Pregunta que corresponde al paso actual.
    val currentQuestion get() = questions[step]

    // Opciones que se deben mostrar AHORA. Para la pregunta de rendimiento cambian según
    // lo elegido en "uso" (la lógica está en SurveyData.optionsFor).
    val currentOptions get() = SurveyData.optionsFor(currentQuestion, answers)

    // true si estamos en la última pregunta (el botón cambia a "Ver recomendaciones").
    val isLastStep get() = step == questions.lastIndex

    // Avance entre 0 y 1 para la barra de progreso (paso 1 de 6 = 1/6, último paso = 1.0).
    val progress get() = (step + 1) / questions.size.toFloat()

    // ¿Esta opción está elegida en la pregunta actual? Sirve para pintar la tarjeta resaltada.
    fun isSelected(optionId: String) =
        optionId in answers[currentQuestion.id].orEmpty()

    // Se llama cuando el usuario toca una tarjeta.
    fun onOptionClick(optionId: String) {
        val q = currentQuestion
        // Lo que ya había elegido en esta pregunta (vacío si todavía no contestaba).
        val current = answers[q.id].orEmpty()

        val updated = if (q.multiple) {
            // Selección múltiple: si ya estaba elegida se quita; si no, se agrega.
            if (optionId in current) current - optionId else current + optionId
        } else {
            // Selección única: la nueva opción reemplaza a la anterior.
            setOf(optionId)
        }

        // Se crea un mapa nuevo con la respuesta actualizada (así Compose se entera).
        var newAnswers = answers + (q.id to updated)

        // Si el usuario CAMBIÓ su respuesta, se borran las respuestas de las preguntas que
        // dependen de esta. Ejemplo: si cambia "Escuela" por "Videojuegos", lo que había
        // elegido en rendimiento ("esc_2") ya no tiene sentido y se limpia.
        if (updated != current) {
            val dependientes = questions.filter { it.dependsOn == q.id }.map { it.id }
            newAnswers = newAnswers - dependientes.toSet()
        }

        answers = newAnswers
    }

    // El botón "Siguiente" solo funciona si la pregunta no es obligatoria
    // o si el usuario ya eligió al menos una opción.
    fun canContinue(): Boolean =
        !currentQuestion.required || answers[currentQuestion.id].orEmpty().isNotEmpty()

    // Avanza un paso (sin pasarse de la última pregunta).
    fun next() {
        if (!isLastStep) step++
    }

    // Retrocede un paso. Devuelve false si ya estaba en el primero (para que la pantalla
    // sepa que debe salir de la encuesta en vez de retroceder).
    fun back(): Boolean {
        if (step == 0) return false
        step--
        return true
    }

    // Se llama al terminar la encuesta (cuando se acaba la pantalla de carga):
    // convierte las respuestas en un perfil y le pide al motor las mejores opciones.
    // Ahora es asíncrono: primero junta candidatos (tienda en línea + catálogo local) y luego
    // el motor los puntúa. isLoading avisa a la pantalla de carga cuándo terminó.
    fun calculateRecommendations() {
        val p = UserProfile.from(answers)
        profile = p
        job?.cancel()
        // Si por alguna razón faltó una respuesta obligatoria, no hay recomendaciones.
        if (p == null) {
            recommendations = emptyList()
            return
        }
        isLoading = true
        job = viewModelScope.launch {
            try {
                val candidates = ProductRepository.candidatesFor(p)
                liveCount = candidates.liveCount
                sourceNote = candidates.note
                recommendations = RecommendationEngine.recommend(p, candidates.products)
            } finally {
                isLoading = false
            }
        }
    }

    // Reinicia todo: vuelve al paso 1 y borra respuestas y recomendaciones (se usa al empezar una encuesta nueva).
    fun reset() {
        job?.cancel()
        isLoading = false
        liveCount = 0
        sourceNote = null
        step = 0
        answers = emptyMap()
        profile = null
        recommendations = emptyList()
    }
}
