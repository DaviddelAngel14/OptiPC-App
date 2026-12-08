package com.example.optipc.data

import com.example.optipc.recommendation.DeviceType
import com.example.optipc.recommendation.Product
import com.example.optipc.recommendation.ProductCatalog
import com.example.optipc.recommendation.UseCase
import com.example.optipc.recommendation.UserProfile
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeout

// Resultado de buscar candidatos: la lista y de dónde salió.
data class CandidateResult(
    val products: List<Product>,
    val liveCount: Int,          // Cuántos vienen de la tienda en línea (0 = solo catálogo local).
    val note: String? = null     // Explicación para el usuario si hubo un problema.
)

// Junta los equipos que el motor va a evaluar: los de la tienda en línea (si se puede)
// MÁS los del catálogo local. Si la tienda falla, el catálogo local garantiza que
// siempre haya recomendaciones.
//
// Para agregar otra tienda (Cyberpuerta, Walmart...) basta con crear otro "source"
// que devuelva List<Product> y sumarlo en fetchLive().
object ProductRepository {

    private const val LIVE_TIMEOUT_MS = 15_000L

    suspend fun candidatesFor(profile: UserProfile): CandidateResult {
        val local = ProductCatalog.products

        if (!MercadoLibreApi.isConfigured) {
            return CandidateResult(local, 0, "Sin conexión a tienda en línea configurada: se usó el catálogo de referencia.")
        }

        return try {
            val live = withTimeout(LIVE_TIMEOUT_MS) { fetchLive(profile) }
            if (live.isEmpty()) {
                CandidateResult(local, 0, "No encontramos equipos en vivo para tu búsqueda: se usó el catálogo de referencia.")
            } else {
                CandidateResult(live + local, live.size)
            }
        } catch (e: Exception) {
            // Sin internet, token inválido, 403, timeout, JSON inesperado, etc.
            CandidateResult(local, 0, "No pudimos consultar Mercado Libre ahora: se usó el catálogo de referencia.")
        }
    }

    private suspend fun fetchLive(profile: UserProfile): List<Product> = coroutineScope {
        // Se busca hasta 20% por encima del tope (el motor da puntos parciales a eso).
        val maxPrice = profile.budget.max?.let { (it.toLong() * 12 / 10).toInt() }
        val types = profile.type?.let { listOf(it) } ?: DeviceType.entries

        types
            .map { type -> async { MercadoLibreApi.search(type, queryFor(type, profile.use), maxPrice) } }
            .flatMap { it.await() }
            .distinctBy { it.id }
    }

    // Texto de búsqueda según tipo de equipo y uso.
    private fun queryFor(type: DeviceType, use: UseCase): String {
        val base = if (type == DeviceType.LAPTOP) "laptop" else "computadora pc escritorio"
        val extra = when (use) {
            UseCase.GAMING -> "gamer"
            UseCase.DISENO -> "diseño ssd"
            UseCase.STREAMING -> "ssd"
            UseCase.ESCUELA -> "ssd"
        }
        return "$base $extra"
    }
}
