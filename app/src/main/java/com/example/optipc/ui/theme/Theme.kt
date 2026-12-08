package com.example.optipc.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta de OptiPC en un solo lugar. Si cambias un color aquí, cambia en toda la app.
object OptiColors {
    val Primary = Color(0xFF00CFFF)    // Cian: botón principal, progreso y bordes seleccionados.
    val Secondary = Color(0xFF7B2CFF)  // Morado: botón secundario y círculos numerados.
    val Accent = Color(0xFF19E6B5)     // Verde menta: palomita de opción seleccionada.
    val Background = Color(0xFF080D1A) // Fondo general de todas las pantallas.
    val Surface = Color(0xFF111A2E)    // Fondo de las tarjetas de opción (un poco más claro).
    val Border = Color(0xFF24304A)     // Borde de tarjetas sin seleccionar y pista de la barra.
    val Muted = Color(0xFF9AA7C2)      // Gris azulado para textos secundarios.
    val Warning = Color(0xFFFFB020)    // Ámbar: puntos a tener en cuenta en las recomendaciones.
}

// Traduce nuestra paleta al sistema de colores de Material 3. Los componentes de Material
// (Button, Text...) leen estos roles automáticamente.
private val OptiScheme = darkColorScheme(
    primary = OptiColors.Primary,
    onPrimary = OptiColors.Background,   // Texto sobre el botón cian: oscuro para contraste.
    secondary = OptiColors.Secondary,
    tertiary = OptiColors.Accent,
    background = OptiColors.Background,
    surface = OptiColors.Surface,
    onBackground = Color.White,          // Texto sobre el fondo.
    onSurface = Color.White              // Texto sobre tarjetas.
)

// Envoltorio del tema: todo composable dentro de OptiPcTheme usa esta paleta.
@Composable
fun OptiPcTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = OptiScheme, content = content)
}
