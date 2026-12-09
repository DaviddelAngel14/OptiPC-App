<p align="center"><img src="docs/logo.png" alt="Logo de OptiPC" width="160"></p>

# OptiPC

App Android nativa (Kotlin) que ayuda a elegir la mejor laptop o PC de escritorio según tu presupuesto y para qué la vas a usar. Contestas una encuesta corta y la app te muestra las 3 mejores opciones con precios reales.

## ¿Qué es y por qué esta idea?

Comprar una computadora es difícil si no sabes de especificaciones: procesador, RAM, gráficos... OptiPC está pensada para **usuarios que no saben nada de hardware**. Se eligió esta idea frente a otras porque:

- Resuelve un problema real y cotidiano (qué comprar sin que te engañen).
- Se puede explicar fácil: un sistema de puntos transparente, sin cajas negras.
- Cubre las capas de un proyecto completo: interfaz, lógica de cálculo y almacenamiento local.

## Descarga

| Plataforma | Enlace |
|---|---|
| Android 8.0+ | [`OptiPC.apk`](https://github.com/DaviddelAngel14/OptiPC-App/releases/latest/download/OptiPC.apk) |

Enlace directo:
`https://github.com/DaviddelAngel14/OptiPC-App/releases/latest/download/OptiPC.apk`

> La app es **solo Android (nativa)**, por eso no hay versión `.ipa`.

## Identidad visual

Estética elegante y tecnológica, con fondo oscuro y los siguientes colores:

| Uso | Color | Código |
|-----|-------|--------|
| Fondo | Azul noche | `#080D1A` |
| Primario | Cian | `#00CFFF` |
| Secundario | Violeta | `#7B2CFF` |
| Acento | Verde menta | `#19E6B5` |

---

## Prerrequisitos

**Para instalar:** un teléfono con Android 8.0 o superior.

**Para desarrollar:** Android Studio (reciente), JDK 17, Android SDK 35 y, opcionalmente, una cuenta de desarrollador de Mercado Libre para precios en vivo.

## Cómo instalarla

**Android**
1. Descarga `OptiPC.apk` desde la sección [Releases](https://github.com/DaviddelAngel14/OptiPC-App/releases/latest).
2. Ábrelo en el teléfono y permite "Instalar apps de origen desconocido" si lo pide.
3. Abre OptiPC.

**iOS:** no disponible (app nativa de Android).

## Cómo funciona

1. **Encuesta:** uso principal (escuela, videojuegos pesados, diseño, streaming), laptop o escritorio, presupuesto, multitarea, almacenamiento y extras.
2. **Búsqueda:** `ProductRepository` consulta Mercado Libre México y suma el catálogo local (`ProductCatalog`). `SpecParser` y `CapacityEstimator` leen y estiman las especificaciones.
3. **Puntuación:** `RecommendationEngine` da hasta 100 puntos a cada equipo:

| Criterio | Puntos |
|---|---|
| Presupuesto | 35 |
| Rendimiento (uso + nivel) | 30 |
| Memoria RAM | 15 |
| Almacenamiento | 10 |
| Tipo (laptop/escritorio) | 10 |

4. **Resultados:** top 3, con detalle, comparador y favoritos guardados en el dispositivo.
5. Si no hay internet o credenciales, usa solo el catálogo local y lo avisa en pantalla.

## Capturas de pantalla

| | | | |
|:-:|:-:|:-:|:-:|
| <img src="docs/imagenes/imagen1.png" width="180"> | <img src="docs/imagenes/imagen2.png" width="180"> | <img src="docs/imagenes/imagen3.png" width="180"> | <img src="docs/imagenes/imagen4.png" width="180"> |
| 1. Inicio | 2. Presupuesto | 3. Uso de la computadora | 4. Laptop o escritorio |
| <img src="docs/imagenes/imagen5.png" width="180"> | <img src="docs/imagenes/imagen6.png" width="180"> | <img src="docs/imagenes/imagen7.png" width="180"> | <img src="docs/imagenes/imagen8.png" width="180"> |
| 5. Recomendaciones | 6. Mis favoritos | 7. Comparando equipos | 8. Comparación |

## Stack tecnológico

- Kotlin 2.0.21 · Jetpack Compose + Material 3
- Arquitectura MVVM (ViewModels + StateFlow)
- Corrutinas para red · API de Mercado Libre México
- Gradle 8.9 (wrapper) / AGP 8.7.3 · minSdk 26 (Android 8) · targetSdk 35
- Pruebas unitarias con JUnit 4
- GitHub Actions para compilar y publicar releases

## Cómo desarrollar

```bash
git clone https://github.com/DaviddelAngel14/OptiPC-App.git
cd OptiPC-App
cp local.properties.example local.properties   # llena ML_CLIENT_ID y ML_CLIENT_SECRET (opcional)
```

1. Abre la carpeta en Android Studio y espera la sincronización de Gradle.
2. Ejecuta en un emulador o teléfono con ▶ Run.
3. Pruebas: `Ctrl+Shift+F10` sobre `app/src/test`, o `./gradlew testDebugUnitTest`.

Estructura principal (`app/src/main/java/com/example/optipc`): `ui/` pantallas · `survey/` encuesta · `recommendation/` motor y catálogo · `data/` API y lectura de especificaciones · `favorites/` · `compare/`.

Más detalle de los precios en vivo en [`README_RECOMENDACIONES.md`](README_RECOMENDACIONES.md).

## Cómo compilarla

```bash
./gradlew assembleDebug
# APK en app/build/outputs/apk/debug/app-debug.apk
```

O en Android Studio: **Build → Build APK(s)**.

**Release automático:** cada `push` a `main` ejecuta `.github/workflows/release.yml`, que corre las pruebas, compila y publica un release nuevo con `OptiPC.apk`. Para precios en vivo en el APK, agrega `ML_CLIENT_ID` y `ML_CLIENT_SECRET` en *Settings → Secrets and variables → Actions*.
