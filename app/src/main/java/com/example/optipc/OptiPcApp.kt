package com.example.optipc

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.optipc.compare.CompareItem
import com.example.optipc.compare.CompareViewModel
import com.example.optipc.favorites.FavoritesViewModel
import com.example.optipc.survey.SurveyViewModel
import com.example.optipc.ui.CompareScreen
import com.example.optipc.ui.FavoritesScreen
import com.example.optipc.ui.HomeScreen
import com.example.optipc.ui.LoadingScreen
import com.example.optipc.ui.ResultsScreen
import com.example.optipc.ui.SurveyScreen
import com.example.optipc.ui.theme.OptiPcTheme

// Lista de pantallas que existen en la app. Usar un enum evita errores de escritura
// (en vez de comparar textos como "inicio" o "encuesta").
// Flujo: Home → Survey → Loading → Results → Home.
// Favorites se abre desde Home o Results; Compare desde Results o Favorites (y regresan a donde estaban).
enum class Screen { Home, Survey, Loading, Results, Favorites, Compare }

// Composable raíz: decide QUÉ pantalla se muestra según el valor de "screen".
@Composable
fun OptiPcApp() {
    // Aplica colores y tipografía de OptiPC a todo lo que esté dentro.
    OptiPcTheme {

        // rememberSaveable guarda la pantalla actual aunque se gire el teléfono.
        // "by" permite usar "screen" directamente en vez de screen.value.
        var screen by rememberSaveable { mutableStateOf(Screen.Home) }

        // viewModel() entrega el MISMO SurveyViewModel mientras la app siga abierta,
        // por eso las respuestas y recomendaciones no se pierden al rotar la pantalla.
        val surveyVm: SurveyViewModel = viewModel()
        // Favoritos (guardados en el teléfono) y datos de la comparación en curso.
        val favVm: FavoritesViewModel = viewModel()
        val compareVm: CompareViewModel = viewModel()

        // A qué pantalla regresar al salir de Favoritos / Comparación.
        var favoritesBack by rememberSaveable { mutableStateOf(Screen.Home) }
        var compareBack by rememberSaveable { mutableStateOf(Screen.Results) }

        // Surface pinta el fondo y, MUY importante, define el color del texto por defecto
        // (onBackground = blanco). Sin Surface el texto saldría negro sobre fondo oscuro.
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            // when funciona como un switch: muestra solo la pantalla activa.
            when (screen) {

                // Inicio: al tocar "Comenzar", se limpia la encuesta y se abre.
                Screen.Home -> HomeScreen(
                    favoritesCount = favVm.favorites.size,
                    onOpenFavorites = {
                        favoritesBack = Screen.Home
                        screen = Screen.Favorites
                    },
                    onStart = {
                        surveyVm.reset()
                        screen = Screen.Survey
                    }
                )

                // Encuesta: al terminar va a la pantalla de carga; si el usuario sale con
                // "Atrás" en el paso 1, regresa al Inicio.
                Screen.Survey -> SurveyScreen(
                    viewModel = surveyVm,
                    onFinish = {
                        surveyVm.calculateRecommendations() // Arranca la búsqueda en segundo plano.
                        screen = Screen.Loading
                    },
                    onExit = { screen = Screen.Home }
                )

                // Carga: al terminar su animación, el motor calcula las recomendaciones
                // y se abre la pantalla de resultados.
                Screen.Loading -> LoadingScreen(
                    isReady = { !surveyVm.isLoading }, // Espera a que termine la consulta a la tienda.
                    onDone = { screen = Screen.Results }
                )

                // Resultados: muestra las computadoras recomendadas.
                Screen.Results -> ResultsScreen(
                    profile = surveyVm.profile,
                    recommendations = surveyVm.recommendations,
                    sourceNote = surveyVm.sourceNote,
                    isFavorite = favVm::isFavorite,
                    onToggleFavorite = favVm::toggle,
                    favoritesCount = favVm.favorites.size,
                    onCompare = {
                        compareVm.show(surveyVm.recommendations.map { CompareItem(it.product, it.score) })
                        compareBack = Screen.Results
                        screen = Screen.Compare
                    },
                    onOpenFavorites = {
                        favoritesBack = Screen.Results
                        screen = Screen.Favorites
                    },
                    onBackToHome = { screen = Screen.Home }
                )

                // Favoritos: lista guardada; se marcan 2-3 para compararlos.
                Screen.Favorites -> FavoritesScreen(
                    favorites = favVm.favorites,
                    selectedIds = favVm.selectedIds,
                    onToggleSelected = { favVm.toggleSelected(it) },
                    onRemove = { favVm.toggle(it.product) },
                    onCompare = {
                        val chosen = favVm.favorites.filter { it.product.id in favVm.selectedIds }
                        compareVm.show(chosen.map { CompareItem(it.product) })
                        compareBack = Screen.Favorites
                        screen = Screen.Compare
                    },
                    onBack = {
                        favVm.clearSelection()
                        screen = favoritesBack
                    }
                )

                // Comparación lado a lado.
                Screen.Compare -> CompareScreen(
                    items = compareVm.items,
                    isFavorite = favVm::isFavorite,
                    onToggleFavorite = favVm::toggle,
                    onBack = { screen = compareBack }
                )
            }
        }
    }
}
