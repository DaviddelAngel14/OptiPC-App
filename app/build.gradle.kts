import java.util.Properties

// Plugins que se aplican a este módulo.
plugins {
    id("com.android.application")                 // Convierte el módulo en una app Android.
    id("org.jetbrains.kotlin.android")            // Habilita Kotlin.
    id("org.jetbrains.kotlin.plugin.compose")     // Compilador de Jetpack Compose.
}

// Lee local.properties (archivo PRIVADO, no se sube a git) para sacar las credenciales de Mercado Libre.
// Va DESPUÉS de plugins { }: Gradle exige que ese bloque sea lo primero del archivo.
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    // Paquete donde se genera la clase R y base del código (debe coincidir con tus carpetas).
    namespace = "com.example.optipc"
    // Versión del SDK de Android contra la que se compila.
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.optipc" // ID único de la app en el teléfono.
        minSdk = 26      // Android 8.0: la versión mínima que debe cubrir OptiPC.
        targetSdk = 35   // Versión de Android para la que está optimizada la app.
        versionCode = 1  // Número interno de versión (sube en cada entrega).
        versionName = "0.1" // Versión visible: primer avance.

        // Credenciales de la API de Mercado Libre (vacías = la app usa solo el catálogo local).
        buildConfigField("String", "ML_CLIENT_ID", "\"${localProps.getProperty("ML_CLIENT_ID", "")}\"")
        buildConfigField("String", "ML_CLIENT_SECRET", "\"${localProps.getProperty("ML_CLIENT_SECRET", "")}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false // Sin ofuscar el código (suficiente para un proyecto escolar).
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Java 17 es el que usa Android Studio actual.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    // Activa Jetpack Compose en este módulo.
    buildFeatures {
        compose = true
        buildConfig = true // Genera BuildConfig con las credenciales de arriba.
    }
}

dependencies {
    // BOM: fija de una sola vez versiones compatibles de todas las librerías Compose.
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)

    implementation("androidx.compose.ui:ui")                      // Base de Compose (Modifier, Box, etc.).
    implementation("androidx.compose.material3:material3")        // Botones, Text, barras de progreso (Material 3).
    implementation("androidx.compose.material:material-icons-core") // Iconos básicos (palomita de selección).
    implementation("androidx.activity:activity-compose:1.9.3")    // setContent{}, BackHandler y modo edge-to-edge.
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7") // viewModel() dentro de Compose.
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1") // Llamadas de red sin bloquear la pantalla.

    testImplementation("junit:junit:4.13.2") // Pruebas del lector de especificaciones y de favoritos.
    testImplementation("org.json:json:20231013") // org.json real para pruebas (en JVM el de Android es un molde vacío).
}
