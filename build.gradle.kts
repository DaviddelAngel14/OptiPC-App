// Archivo raíz: solo DECLARA las versiones de los plugins (apply false = no se
// aplican aquí, se aplican en app/build.gradle.kts).
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    // Desde Kotlin 2.0 el compilador de Compose viene como plugin de Kotlin.
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}
