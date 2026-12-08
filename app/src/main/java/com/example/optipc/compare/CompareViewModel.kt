package com.example.optipc.compare

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.optipc.recommendation.Product

// Un equipo dentro de la comparación. score = compatibilidad (null si viene de favoritos,
// donde no hay encuesta que lo califique).
data class CompareItem(val product: Product, val score: Int? = null)

// Guarda QUÉ se está comparando para que no se pierda al girar el teléfono.
class CompareViewModel : ViewModel() {
    var items by mutableStateOf<List<CompareItem>>(emptyList())
        private set

    fun show(list: List<CompareItem>) {
        items = list
    }
}
