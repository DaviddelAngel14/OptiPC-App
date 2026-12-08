package com.example.optipc

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

// MainActivity es la ÚNICA Activity de la app. Toda la interfaz se dibuja con Compose,
// así que aquí solo se prepara la ventana y se arranca OptiPcApp().
class MainActivity : ComponentActivity() {

    // onCreate se ejecuta una vez cuando Android crea la pantalla.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Dibuja la app debajo de la barra de estado y la de navegación (pantalla completa).
        // SystemBarStyle.dark(TRANSPARENT) deja ambas barras transparentes con iconos CLAROS,
        // para que se vean sobre el fondo oscuro de OptiPC.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        // setContent reemplaza el XML tradicional: lo que va dentro es la UI en Compose.
        setContent {
            OptiPcApp()
        }
    }
}
