package com.example.optipc.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.optipc.recommendation.Product
import com.example.optipc.ui.theme.OptiColors

private val HeartRed = Color(0xFFFF4D6D)

// Corazón de favoritos: ♥ rojo = guardado, ♡ gris = no guardado. Se usa como texto
// (no como icono) para no depender de librerías extra.
@Composable
fun HeartButton(isFavorite: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = if (isFavorite) "♥" else "♡",
        fontSize = 28.sp,
        color = if (isFavorite) HeartRed else OptiColors.Muted,
        modifier = modifier
            .semantics { contentDescription = if (isFavorite) "Quitar de favoritos" else "Guardar en favoritos" }
            .clickable { onClick() }
            .padding(6.dp)
    )
}

// Abre la página del equipo en la tienda; si no hay enlace directo, busca en Google.
@Composable
fun rememberOpenProduct(): (Product) -> Unit {
    val uriHandler = LocalUriHandler.current
    return { p ->
        val destino = p.url ?: ("https://www.google.com/search?q=" + android.net.Uri.encode("${p.name} precio México"))
        uriHandler.openUri(destino)
    }
}

// Texto de las barritas de rendimiento: nivel 2 → "●●○".
fun levelDots(level: Int): String = "●".repeat(level.coerceIn(0, 3)) + "○".repeat(3 - level.coerceIn(0, 3))

fun levelName(level: Int): String = when (level) {
    0 -> "No apta"
    1 -> "Básico"
    2 -> "Medio"
    else -> "Alto"
}
