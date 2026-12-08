// Dónde Gradle busca los PLUGINS (Android, Kotlin) al configurar el proyecto.
pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

// Dónde Gradle busca las LIBRERÍAS (Compose, AndroidX) que usa la app.
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Nombre del proyecto y módulos que lo forman (solo "app").
rootProject.name = "OptiPC"
include(":app")
