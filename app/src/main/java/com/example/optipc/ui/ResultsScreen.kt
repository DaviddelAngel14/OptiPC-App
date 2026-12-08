package com.example.optipc.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.optipc.recommendation.Product
import com.example.optipc.recommendation.ProductCatalog
import com.example.optipc.recommendation.Recommendation
import com.example.optipc.recommendation.UserProfile
import com.example.optipc.recommendation.toMxn
import com.example.optipc.ui.theme.OptiColors

// Pantalla de RESULTADOS: muestra las computadoras recomendadas, de la más a la menos compatible.
//  - profile: perfil del usuario (solo se usa para el resumen de arriba).
//  - recommendations: lista que calculó el motor.
//  - sourceNote: aviso si no se pudo consultar la tienda en línea (null = todo bien).
//  - onBackToHome: acción para volver al Inicio.
@Composable
fun ResultsScreen(
    profile: UserProfile?,
    recommendations: List<Recommendation>,
    sourceNote: String?,
    isFavorite: (String) -> Boolean,
    onToggleFavorite: (Product) -> Unit,
    favoritesCount: Int,
    onCompare: () -> Unit,
    onOpenFavorites: () -> Unit,
    onBackToHome: () -> Unit
) {
    // El botón "Atrás" del teléfono regresa al Inicio (en vez de cerrar la app o volver a la carga).
    BackHandler { onBackToHome() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OptiColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        // ---- ENCABEZADO ----
        Text("Tus recomendaciones", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = OptiColors.Primary)

        // Resumen de lo que eligió, ej. "Para: Videojuegos pesados · Calidad alta".
        // let ejecuta el bloque solo si profile NO es null.
        profile?.let {
            Spacer(Modifier.height(4.dp))
            Text("Para: ${it.useLabel} · ${it.levelLabel}", color = OptiColors.Muted)
        }
        Spacer(Modifier.height(12.dp))

        // ---- ACCIONES: comparar y favoritos ----
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onCompare,
                enabled = recommendations.size >= 2, // Comparar necesita al menos 2 equipos.
                modifier = Modifier.weight(1f).height(44.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, if (recommendations.size >= 2) OptiColors.Primary else OptiColors.Border)
            ) { Text("Comparar", color = if (recommendations.size >= 2) OptiColors.Primary else OptiColors.Muted) }

            OutlinedButton(
                onClick = onOpenFavorites,
                modifier = Modifier.weight(1f).height(44.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, OptiColors.Secondary)
            ) { Text("♥ Favoritos ($favoritesCount)", color = OptiColors.Secondary) }
        }
        Spacer(Modifier.height(14.dp))

        // ---- CONTENIDO ----
        if (recommendations.isEmpty()) {
            // Caso raro: no hay recomendaciones (faltó una respuesta). Se muestra un mensaje.
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No pudimos calcular recomendaciones. Vuelve a intentar la encuesta.",
                    color = OptiColors.Muted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Lista desplazable con una tarjeta por recomendación.
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Si ni la mejor opción llega a 60%, se avisa que ninguna cumple todo.
                // Si falló la consulta en línea, se avisa que son precios de referencia.
                if (sourceNote != null) {
                    item { SourceNoteBanner(sourceNote) }
                }
                if (recommendations.first().score < 60) {
                    item { LowMatchBanner() }
                }
                // itemsIndexed da también la posición (0, 1, 2) para numerar #1, #2, #3.
                itemsIndexed(recommendations, key = { _, rec -> rec.product.id }) { index, rec ->
                    RecommendationCard(
                        rank = index + 1,
                        rec = rec,
                        isFavorite = isFavorite(rec.product.id),
                        onToggleFavorite = { onToggleFavorite(rec.product) }
                    )
                }
                // Aviso final: los precios son de referencia y pueden cambiar o estar agotados.
                item {
                    Text(
                        ProductCatalog.PRICE_NOTE,
                        color = OptiColors.Muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // ---- BOTÓN INFERIOR ----
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onBackToHome,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OptiColors.Primary,
                contentColor = OptiColors.Background
            )
        ) {
            Text("Volver al inicio", fontWeight = FontWeight.SemiBold)
        }
    }
}

// Aviso ámbar que aparece cuando ninguna opción cumple bien con lo que se pidió.
@Composable
private fun LowMatchBanner() {
    Text(
        "Ninguna opción cumple todo lo que pediste. Estas son las más cercanas; " +
            "con un presupuesto mayor o pidiendo un rendimiento menor tendrás mejores resultados.",
        color = OptiColors.Warning,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, OptiColors.Warning, RoundedCornerShape(12.dp))
            .padding(12.dp)
    )
}

// Aviso discreto cuando se usó el catálogo local en lugar de precios en vivo.
@Composable
private fun SourceNoteBanner(text: String) {
    Text(
        text,
        color = OptiColors.Muted,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, OptiColors.Border, RoundedCornerShape(12.dp))
            .padding(12.dp)
    )
}

// Tarjeta de UNA recomendación: nombre, precio, compatibilidad, especificaciones, razones y avisos.
@Composable
private fun RecommendationCard(
    rank: Int,
    rec: Recommendation,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    val p = rec.product
    val shape = RoundedCornerShape(18.dp)

    // Permite abrir una dirección web en el navegador del teléfono.
    val uriHandler = LocalUriHandler.current

    // Color según qué tan compatible es: verde (80+), cian (60 a 79) o ámbar (menos de 60).
    val scoreColor = when {
        rec.score >= 80 -> OptiColors.Accent
        rec.score >= 60 -> OptiColors.Primary
        else -> OptiColors.Warning
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(OptiColors.Surface)
            // La mejor opción (#1) tiene borde cian para destacarla.
            .border(1.5.dp, if (rank == 1) OptiColors.Primary else OptiColors.Border, shape)
            .padding(16.dp)
    ) {
        // Etiqueta de posición + corazón de favoritos a la derecha.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (rank == 1) "#1 · Mejor opción para ti" else "#$rank",
                color = if (rank == 1) OptiColors.Accent else OptiColors.Muted,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            HeartButton(isFavorite = isFavorite, onClick = onToggleFavorite)
        }
        Spacer(Modifier.height(4.dp))

        // Nombre y "tipo · precio".
        Text(p.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("${p.type.label} · ${p.price.toMxn()}", color = OptiColors.Muted)
        // Dónde se vio ese precio.
        // Precio en vivo (consultado ahora a la tienda) o de referencia (catálogo local).
        Text(
            if (p.isLive) "Precio actual en ${p.store} (consultado ahora)" else "Precio de referencia en ${p.store}",
            color = if (p.isLive) OptiColors.Accent else OptiColors.Muted,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))

        // Porcentaje de compatibilidad + barra de progreso.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Compatibilidad", color = OptiColors.Muted)
            Text("${rec.score}%", color = scoreColor, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { rec.score / 100f }, // De 0 a 100 se pasa a 0.0 – 1.0.
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = scoreColor,
            trackColor = OptiColors.Border
        )
        Spacer(Modifier.height(14.dp))

        // Especificaciones del equipo.
        SpecLine("Procesador", p.cpu)
        SpecLine("Gráficos", p.gpu)
        SpecLine("Memoria RAM", "${p.ramGb} GB")
        SpecLine("Almacenamiento", p.storageLabel)

        // Razones a favor (solo si hay).
        if (rec.pros.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text("Por qué te la recomendamos", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            rec.pros.forEach { BulletLine("✓", OptiColors.Accent, it) }
        }

        // Puntos en contra (solo si hay).
        if (rec.cons.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text("A tener en cuenta", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            rec.cons.forEach { BulletLine("!", OptiColors.Warning, it) }
        }

        // Botón para ver el precio actual. Si el equipo tiene enlace directo a la tienda se abre ese;
        // si no, se abre una búsqueda en Google con el nombre del equipo (Uri.encode arma el texto de forma segura).
        Spacer(Modifier.height(14.dp))
        OutlinedButton(
            onClick = {
                val destino = p.url
                    ?: ("https://www.google.com/search?q=" + Uri.encode("${p.name} precio México"))
                uriHandler.openUri(destino)
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, OptiColors.Secondary)
        ) {
            Text(if (p.isLive) "Ver publicación en ${p.store}" else "Ver precio actual en tienda", color = OptiColors.Secondary)
        }
    }
}

// Una línea de especificación: "Etiqueta: valor".
@Composable
private fun SpecLine(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text("$label: ", color = OptiColors.Muted, style = MaterialTheme.typography.bodyMedium)
        // weight(1f) deja que el valor ocupe el resto del ancho y se acomode en varias líneas si es largo.
        Text(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

// Una línea con símbolo de color a la izquierda ("✓" verde o "!" ámbar) y el texto a la derecha.
@Composable
private fun BulletLine(symbol: String, color: Color, text: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(symbol, color = color, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}
