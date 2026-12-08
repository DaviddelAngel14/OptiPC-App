package com.example.optipc.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.optipc.compare.CompareItem
import com.example.optipc.recommendation.Product
import com.example.optipc.recommendation.UseCase
import com.example.optipc.recommendation.toMxn
import com.example.optipc.ui.theme.OptiColors

// Pantalla de COMPARACIÓN: 2 o 3 equipos lado a lado. Cada dato va en su propia fila (etiqueta
// arriba, un valor por equipo debajo) para que quepan 3 columnas en un teléfono.
// Lo MEJOR de cada fila se resalta en verde (solo si hay diferencia entre los equipos).
@Composable
fun CompareScreen(
    items: List<CompareItem>,
    isFavorite: (String) -> Boolean,
    onToggleFavorite: (Product) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val openProduct = rememberOpenProduct()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OptiColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        Text("Comparación", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = OptiColors.Primary)
        Spacer(Modifier.height(4.dp))
        Text("Lo mejor de cada fila está en verde.", color = OptiColors.Muted)
        Spacer(Modifier.height(12.dp))

        if (items.size < 2) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Elige al menos 2 equipos para compararlos.", color = OptiColors.Muted)
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val products = items.map { it.product }

                // ---- Encabezados: nombre + corazón ----
                Row(Modifier.fillMaxWidth()) {
                    products.forEach { p ->
                        Cell {
                            HeartButton(isFavorite(p.id), { onToggleFavorite(p) })
                            Text(
                                p.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 5,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Summary(items)
                Spacer(Modifier.height(6.dp))

                // ---- Datos generales ----
                if (items.all { it.score != null }) {
                    val scores = items.map { it.score!! }
                    CompareRow("Compatibilidad", scores.map { "$it%" }, best(scores, higherIsBetter = true))
                }
                val prices = products.map { it.price }
                CompareRow("Precio", products.map { it.price.toMxn() }, best(prices, higherIsBetter = false))
                CompareRow("Tienda", products.map { it.store + if (it.isLive) " (en vivo)" else " (referencia)" })
                CompareRow("Tipo", products.map { it.type.label })
                CompareRow("Procesador", products.map { it.cpu })
                CompareRow("Gráficos", products.map { it.gpu })
                val rams = products.map { it.ramGb }
                CompareRow("Memoria RAM", products.map { "${it.ramGb} GB" }, best(rams, true))
                val storages = products.map { it.storageGb }
                CompareRow("Almacenamiento", products.map { it.storageLabel }, best(storages, true))

                // ---- Rendimiento por uso (nivel máximo estimado, 0 a 3) ----
                SectionTitle("Rendimiento estimado por uso")
                listOf(
                    UseCase.ESCUELA to "Escuela y oficina",
                    UseCase.GAMING to "Videojuegos",
                    UseCase.DISENO to "Diseño y edición",
                    UseCase.STREAMING to "Streaming"
                ).forEach { (use, label) ->
                    val levels = products.map { it.capacity[use] ?: 0 }
                    CompareRow(label, levels.map { "${levelDots(it)}\n${levelName(it)}" }, best(levels, true))
                }

                // ---- Botones de tienda ----
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth()) {
                    products.forEach { p ->
                        Cell {
                            OutlinedButton(
                                onClick = { openProduct(p) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Ver", color = OptiColors.Secondary, fontSize = 13.sp) }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Los niveles de rendimiento son estimaciones según procesador, gráficos y RAM.",
                    color = OptiColors.Muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = OptiColors.Primary, contentColor = OptiColors.Background)
        ) { Text("Volver", fontWeight = FontWeight.SemiBold) }
    }
}

// Índices de los valores "mejores" de una fila. Vacío si todos son iguales (nada que resaltar).
private fun best(values: List<Int>, higherIsBetter: Boolean): Set<Int> {
    if (values.distinct().size <= 1) return emptySet()
    val target = if (higherIsBetter) values.max() else values.min()
    return values.indices.filter { values[it] == target }.toSet()
}

// Una "columna": ocupa partes iguales del ancho disponible.
@Composable
private fun RowScope.Cell(content: @Composable () -> Unit) {
    Column(Modifier.weight(1f).padding(horizontal = 4.dp)) { content() }
}

@Composable
private fun SectionTitle(text: String) {
    Spacer(Modifier.height(10.dp))
    Text(text, fontWeight = FontWeight.SemiBold, color = OptiColors.Primary)
}

// Una fila de la tabla: etiqueta gris arriba y un valor por equipo debajo.
@Composable
private fun CompareRow(label: String, values: List<String>, bestIdx: Set<Int> = emptySet()) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Text(label, color = OptiColors.Muted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 4.dp))
        Spacer(Modifier.height(2.dp))
        Row(Modifier.fillMaxWidth()) {
            values.forEachIndexed { i, v ->
                val isBest = i in bestIdx
                Cell {
                    Text(
                        v,
                        fontSize = 13.sp,
                        fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal,
                        color = if (isBest) OptiColors.Accent else Color.White
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(OptiColors.Border))
    }
}

// Resumen rápido: quién gana en lo más importante.
@Composable
private fun Summary(items: List<CompareItem>) {
    val lines = buildList {
        items.minByOrNull { it.product.price }?.let { add("Más barato: ${it.product.name.short()} (${it.product.price.toMxn()})") }
        items.maxByOrNull { it.product.ramGb }?.takeIf { m -> items.any { it.product.ramGb < m.product.ramGb } }
            ?.let { add("Más RAM: ${it.product.name.short()} (${it.product.ramGb} GB)") }
        if (items.all { it.score != null }) {
            items.maxByOrNull { it.score!! }?.let { add("Más compatible contigo: ${it.product.name.short()} (${it.score}%)") }
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, OptiColors.Border, RoundedCornerShape(12.dp))
            .background(OptiColors.Surface, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        lines.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
    }
}

private fun String.short() = if (length > 38) take(36).trimEnd() + "…" else this
