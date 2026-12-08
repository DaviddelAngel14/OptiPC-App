package com.example.optipc.ui

import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.optipc.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.optipc.ui.theme.OptiColors

// Pantalla de INICIO (bienvenida). Recibe una sola acción: qué hacer al tocar "Comenzar".
// La pantalla no decide a dónde ir; solo avisa con onStart() y OptiPcApp navega.
@Composable
fun HomeScreen(favoritesCount: Int, onOpenFavorites: () -> Unit, onStart: () -> Unit) {

    // Columna principal que ocupa toda la pantalla y ordena los elementos de arriba a abajo.
    Column(
        modifier = Modifier
            .fillMaxSize()
            // Fondo con degradado vertical: oscuro arriba, un poco más claro al centro, oscuro abajo.
            .background(
                Brush.verticalGradient(
                    listOf(OptiColors.Background, OptiColors.Surface, OptiColors.Background)
                )
            )
            .statusBarsPadding()      // Deja espacio para la barra de estado (hora, batería).
            .navigationBarsPadding()  // Deja espacio para la barra de navegación inferior.
            .padding(24.dp),          // Margen interno de 24dp en los cuatro lados.
        horizontalAlignment = Alignment.CenterHorizontally,
        // SpaceBetween reparte 3 bloques: arriba (logo), centro (pasos) y abajo (botón).
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Pequeño espacio superior para que el logo no quede pegado al borde.
        Spacer(Modifier.height(24.dp))

        // ---- BLOQUE 1: logo, nombre y descripción ----
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            // Image(painterResource(R.drawable.tu_logo), contentDescription = "Logo OptiPC")
            Image(
                painter = painterResource(R.drawable.mi_logo),
                contentDescription = "Logo OptiPC",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(180.dp)
                    .clip(RoundedCornerShape(28.dp))
            )

            Spacer(Modifier.height(20.dp))

            // Descripción corta de qué hace la app.
            Text(
                "Encuentra la computadora ideal según tu presupuesto y lo que necesitas hacer con ella.",
                style = MaterialTheme.typography.bodyLarge,
                color = OptiColors.Muted,
                textAlign = TextAlign.Center
            )
        }

        // ---- BLOQUE 2: cómo funciona (3 pasos) ----
        // spacedBy(12.dp) pone 12dp de separación entre cada elemento de la columna.
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StepItem("1", "Responde una encuesta corta de 6 pasos")
            StepItem("2", "Calculamos las mejores opciones para ti")
            StepItem("3", "Compara y guarda tus favoritas")
        }

        // ---- BLOQUE 3: botones ----
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onStart, // Avisa a OptiPcApp que el usuario quiere empezar.
            modifier = Modifier
                .fillMaxWidth()   // Ocupa todo el ancho disponible.
                .height(56.dp),   // Alto cómodo para tocar con el dedo.
            shape = RoundedCornerShape(16.dp), // Esquinas redondeadas.
            colors = ButtonDefaults.buttonColors(
                containerColor = OptiColors.Primary, // Fondo cian.
                contentColor = OptiColors.Background // Texto oscuro para buen contraste.
            )
        ) {
            Text("Comenzar encuesta", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }

        // Acceso a los favoritos guardados (aparece siempre; muestra cuántos hay).
        OutlinedButton(
            onClick = onOpenFavorites,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, OptiColors.Secondary)
        ) {
            Text("♥ Mis favoritos ($favoritesCount)", color = OptiColors.Secondary)
        }
        }
    }
}

// Una fila de la lista "cómo funciona": círculo morado con número + texto.
// Es private porque solo se usa dentro de este archivo.
@Composable
private fun StepItem(number: String, text: String) {
    // Row coloca los elementos en horizontal; CenterVertically los alinea al centro.
    Row(verticalAlignment = Alignment.CenterVertically) {

        // Círculo morado de 32dp con el número centrado.
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(OptiColors.Secondary),
            contentAlignment = Alignment.Center
        ) {
            Text(number, fontWeight = FontWeight.Bold)
        }

        // Separación horizontal entre el círculo y el texto.
        Spacer(Modifier.width(12.dp))

        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}
