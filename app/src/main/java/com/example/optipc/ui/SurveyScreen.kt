package com.example.optipc.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.optipc.survey.SurveyOption
import com.example.optipc.survey.SurveyViewModel
import com.example.optipc.ui.theme.OptiColors

// Pantalla de la ENCUESTA. Muestra UNA pregunta a la vez; lo que cambia entre pasos
// lo decide el ViewModel. Parámetros:
//  - viewModel: guarda paso y respuestas.
//  - onFinish: se llama al terminar el último paso, entregando todas las respuestas.
//  - onExit: se llama si el usuario retrocede desde el primer paso (vuelve al Inicio).
@Composable
fun SurveyScreen(
    viewModel: SurveyViewModel,
    onFinish: (Map<String, Set<String>>) -> Unit,
    onExit: () -> Unit
) {
    // Pregunta del paso actual. Al cambiar el paso, esta pantalla se redibuja sola.
    val question = viewModel.currentQuestion

    // Intercepta el botón/gesto "Atrás" del teléfono: retrocede un paso de la encuesta.
    // Si ya estaba en el primero (back() devuelve false), sale al Inicio.
    BackHandler { if (!viewModel.back()) onExit() }

    // Columna principal de toda la pantalla.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OptiColors.Background)
            .statusBarsPadding()      // Espacio para la barra de estado.
            .navigationBarsPadding()  // Espacio para la barra de navegación.
            .padding(20.dp)
    ) {

        // ---- ENCABEZADO: "Paso X de N" + barra de progreso ----
        Text(
            "Paso ${viewModel.step + 1} de ${viewModel.questions.size}", // +1 porque el índice empieza en 0.
            color = OptiColors.Muted,
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { viewModel.progress }, // Valor entre 0 y 1 calculado en el ViewModel.
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)), // Puntas redondeadas.
            color = OptiColors.Primary,          // Parte llena de la barra.
            trackColor = OptiColors.Border       // Parte vacía de la barra.
        )

        // ---- PREGUNTA: título y subtítulo ----
        Spacer(Modifier.height(24.dp))
        Text(question.title, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(question.subtitle, color = OptiColors.Muted)
        Spacer(Modifier.height(20.dp))

        // ---- OPCIONES: lista desplazable de tarjetas ----
        // weight(1f) hace que la lista ocupe TODO el espacio sobrante, empujando los botones
        // hacia abajo. LazyColumn permite hacer scroll si las opciones no caben en pantalla.
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp) // Separación entre tarjetas.
        ) {
            // items() crea una tarjeta por cada opción. Las opciones se piden al ViewModel
            // (currentOptions) porque en la pregunta de rendimiento cambian según el "uso"
            // elegido antes. "key" ayuda a Compose a identificar cada tarjeta de forma estable.
            items(viewModel.currentOptions, key = { it.id }) { option ->
                OptionCard(
                    option = option,
                    selected = viewModel.isSelected(option.id), // ¿Está elegida?
                    onClick = { viewModel.onOptionClick(option.id) } // Al tocar, el ViewModel actualiza.
                )
            }
        }

        // ---- BOTONES INFERIORES: Atrás y Siguiente ----
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            // Botón "Atrás": borde morado, sin relleno (estilo secundario).
            // weight(1f) vs weight(2f): "Siguiente" ocupa el doble de ancho que "Atrás".
            OutlinedButton(
                onClick = { if (!viewModel.back()) onExit() },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, OptiColors.Secondary)
            ) {
                Text("Atrás", color = OptiColors.Secondary)
            }

            // Botón "Siguiente" / "Ver recomendaciones" (estilo principal).
            Button(
                onClick = {
                    // En el último paso entrega las respuestas; en los demás solo avanza.
                    if (viewModel.isLastStep) onFinish(viewModel.answers) else viewModel.next()
                },
                // Deshabilitado hasta que el usuario conteste (si la pregunta es obligatoria).
                enabled = viewModel.canContinue(),
                modifier = Modifier
                    .weight(2f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OptiColors.Primary,
                    contentColor = OptiColors.Background,
                    disabledContainerColor = OptiColors.Border, // Gris cuando está deshabilitado.
                    disabledContentColor = OptiColors.Muted
                )
            ) {
                Text(
                    if (viewModel.isLastStep) "Ver recomendaciones" else "Siguiente",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// Tarjeta de UNA opción. Cambia de aspecto si está seleccionada:
// fondo cian translúcido, borde cian y palomita verde.
@Composable
private fun OptionCard(option: SurveyOption, selected: Boolean, onClick: () -> Unit) {
    // Se guarda la forma en una variable porque se usa tres veces (recorte, fondo y borde).
    val shape = RoundedCornerShape(16.dp)

    // El ORDEN de los modifiers importa: primero se recorta, luego se pinta el fondo y el
    // borde, luego se hace clickable y al final se agrega el padding interno.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                // alpha = 0.12f → cian al 12% de opacidad cuando está seleccionada.
                if (selected) OptiColors.Primary.copy(alpha = 0.12f) else OptiColors.Surface
            )
            .border(1.5.dp, if (selected) OptiColors.Primary else OptiColors.Border, shape)
            .clickable(onClick = onClick) // Toda la tarjeta es tocable.
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Textos a la izquierda. weight(1f) los deja ocupar el espacio sobrante para que
        // la palomita quede pegada a la derecha.
        Column(Modifier.weight(1f)) {
            Text(option.label, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)

            // let ejecuta el bloque solo si description NO es null.
            option.description?.let {
                Spacer(Modifier.height(2.dp))
                Text(it, color = OptiColors.Muted, style = MaterialTheme.typography.bodyMedium)
            }
        }

        // La palomita solo aparece cuando la opción está seleccionada.
        if (selected) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = "Seleccionado", // Texto para lectores de pantalla (accesibilidad).
                tint = OptiColors.Accent
            )
        }
    }
}
