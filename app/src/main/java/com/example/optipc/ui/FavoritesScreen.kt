package com.example.optipc.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.optipc.favorites.FavoriteItem
import com.example.optipc.favorites.FavoritesViewModel
import com.example.optipc.recommendation.toMxn
import com.example.optipc.ui.theme.OptiColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Pantalla de FAVORITOS (guardados en el teléfono). El usuario puede marcar de 2 a 3 con la
// casilla y tocar "Comparar".
@Composable
fun FavoritesScreen(
    favorites: List<FavoriteItem>,
    selectedIds: Set<String>,
    onToggleSelected: (String) -> Unit,
    onRemove: (FavoriteItem) -> Unit,
    onCompare: () -> Unit,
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
        Text("Mis favoritos", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = OptiColors.Primary)
        Spacer(Modifier.height(4.dp))
        Text(
            if (favorites.isEmpty()) "Aún no guardas ninguno."
            else "Marca de 2 a ${FavoritesViewModel.MAX_COMPARE} para compararlos.",
            color = OptiColors.Muted
        )
        Spacer(Modifier.height(16.dp))

        if (favorites.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    "Toca el corazón ♡ en cualquier recomendación para guardarla aquí. " +
                        "Se quedará guardada aunque cierres la app.",
                    color = OptiColors.Muted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favorites, key = { it.product.id }) { fav ->
                    val p = fav.product
                    val selected = p.id in selectedIds
                    val shape = RoundedCornerShape(16.dp)
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(OptiColors.Surface)
                            .border(1.5.dp, if (selected) OptiColors.Primary else OptiColors.Border, shape)
                            .clickable { onToggleSelected(p.id) }
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Checkbox(
                                checked = selected,
                                onCheckedChange = { onToggleSelected(p.id) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = OptiColors.Primary,
                                    checkmarkColor = OptiColors.Background,
                                    uncheckedColor = OptiColors.Muted
                                )
                            )
                            Column(Modifier.weight(1f)) {
                                Text(p.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("${p.type.label} · ${p.price.toMxn()}", color = OptiColors.Muted)
                            }
                            HeartButton(isFavorite = true, onClick = { onRemove(fav) })
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${p.cpu} · ${p.gpu}\n${p.ramGb} GB RAM · ${p.storageLabel}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(6.dp))
                        // El precio es el de ese día: puede haber cambiado.
                        Text(
                            "Precio al guardarlo (${formatDate(fav.savedAt)}) en ${p.store}. Confírmalo en la tienda.",
                            color = OptiColors.Muted,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { openProduct(p) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("Ver en tienda", color = OptiColors.Secondary) }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        val canCompare = selectedIds.size >= 2
        Button(
            onClick = onCompare,
            enabled = canCompare,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OptiColors.Primary,
                contentColor = OptiColors.Background,
                disabledContainerColor = OptiColors.Border,
                disabledContentColor = OptiColors.Muted
            )
        ) {
            Text(
                if (canCompare) "Comparar seleccionados (${selectedIds.size})" else "Selecciona 2 o más para comparar",
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Volver", color = OptiColors.Muted) }
    }
}

private fun formatDate(millis: Long): String =
    if (millis <= 0) "fecha desconocida" else SimpleDateFormat("dd/MM/yyyy", Locale("es", "MX")).format(Date(millis))
