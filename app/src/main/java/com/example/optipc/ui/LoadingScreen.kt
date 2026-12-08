package com.example.optipc.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.optipc.ui.theme.OptiColors
import kotlinx.coroutines.delay

// Pantalla de CARGA que aparece entre la encuesta y los resultados.
// El cálculo del motor es casi instantáneo; esta pantalla da una breve pausa con mensajes
// para que el usuario sienta que la app "está analizando" sus respuestas.
// Al terminar los mensajes llama a onDone(), que calcula las recomendaciones y abre Resultados.
@Composable
fun LoadingScreen(isReady: () -> Boolean, onDone: () -> Unit) {

    // Mensajes que se muestran uno tras otro.
    val messages = listOf(
        "Analizando tus respuestas…",
        "Comparando equipos…",
        "Calculando tu mejor opción…"
    )

    // Índice del mensaje actual. Al cambiar, el Text se redibuja con el nuevo mensaje.
    var messageIndex by remember { mutableIntStateOf(0) }

    // Mientras carga se bloquea el botón "Atrás" (el bloque vacío no hace nada).
    BackHandler { }

    // LaunchedEffect(Unit) se ejecuta UNA vez cuando aparece la pantalla.
    // Recorre los mensajes (0,7 segundos cada uno) y al final avisa que terminó.
    LaunchedEffect(Unit) {
        for (i in messages.indices) {
            messageIndex = i
            delay(700)
        }
        // Si la consulta a la tienda sigue en curso, se sigue mostrando el último mensaje.
        while (!isReady()) delay(150)
        onDone()
    }

    // Contenido centrado en pantalla: círculo de progreso + mensaje.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OptiColors.Background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(64.dp),
            color = OptiColors.Primary,
            strokeWidth = 5.dp
        )
        Spacer(Modifier.height(24.dp))
        Text(
            messages[messageIndex],
            style = MaterialTheme.typography.titleMedium,
            color = OptiColors.Muted,
            textAlign = TextAlign.Center
        )
    }
}
