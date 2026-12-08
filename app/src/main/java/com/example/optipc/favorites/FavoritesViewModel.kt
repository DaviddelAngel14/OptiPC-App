package com.example.optipc.favorites

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.optipc.recommendation.Product

// Guarda los favoritos en el teléfono (SharedPreferences: un archivo pequeño privado de la app).
// Sobreviven a cerrar la app y a reiniciar el teléfono; se borran solo si el usuario los quita
// o desinstala/borra los datos de la app.
class FavoritesViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("optipc_favorites", Context.MODE_PRIVATE)

    // Lista de favoritos (el más reciente primero). Al ser estado de Compose, las pantallas
    // que la leen se redibujan solas cuando cambia.
    var favorites by mutableStateOf(ProductJson.decode(prefs.getString(KEY, null)))
        private set

    // Equipos marcados en la pantalla de favoritos para compararlos (máximo MAX_COMPARE).
    var selectedIds by mutableStateOf<Set<String>>(emptySet())
        private set

    fun isFavorite(id: String) = favorites.any { it.product.id == id }

    // Corazón: si ya era favorito lo quita; si no, lo agrega arriba de la lista.
    fun toggle(product: Product) {
        favorites = if (isFavorite(product.id)) {
            selectedIds = selectedIds - product.id
            favorites.filterNot { it.product.id == product.id }
        } else {
            listOf(FavoriteItem(product, System.currentTimeMillis())) + favorites
        }
        prefs.edit().putString(KEY, ProductJson.encode(favorites)).apply()
    }

    // Marca/desmarca un favorito para comparar. Devuelve false si ya hay MAX_COMPARE marcados.
    fun toggleSelected(id: String): Boolean {
        if (id in selectedIds) {
            selectedIds = selectedIds - id
            return true
        }
        if (selectedIds.size >= MAX_COMPARE) return false
        selectedIds = selectedIds + id
        return true
    }

    fun clearSelection() {
        selectedIds = emptySet()
    }

    companion object {
        private const val KEY = "items"
        const val MAX_COMPARE = 3
    }
}
