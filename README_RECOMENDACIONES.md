# Recomendaciones con precios en vivo (Mercado Libre)

## Cómo funciona
1. Termina la encuesta → `SurveyViewModel.calculateRecommendations()` arranca en segundo plano.
2. `ProductRepository` consulta la API de Mercado Libre México (según tipo de equipo, uso y presupuesto)
   y suma los equipos del catálogo local (`ProductCatalog`).
3. `SpecParser` lee procesador/GPU/RAM/almacenamiento del título y atributos; `CapacityEstimator`
   estima el nivel (0–3) por uso. Publicaciones con datos dudosos se descartan.
4. El `RecommendationEngine` (sin cambios de lógica) puntúa todo y muestra el top 3.
5. Si no hay credenciales, no hay internet o la API falla → se usa solo el catálogo local y
   la pantalla de resultados lo avisa.

## Configuración (obligatoria para precios en vivo)
La búsqueda pública de Mercado Libre exige autenticación (devuelve 403 sin token).
1. Crea una app en https://developers.mercadolibre.com.mx
2. Copia `local.properties.example` a `local.properties` y llena `ML_CLIENT_ID` y `ML_CLIENT_SECRET`.
3. Sincroniza Gradle y ejecuta.

⚠️ Las credenciales se compilan dentro del APK; para un proyecto escolar está bien, pero
en producción deben vivir en un backend propio que haga las consultas.

## Agregar otra tienda
Crea un objeto como `MercadoLibreApi` que devuelva `List<Product>` (con `isLive = true`) y
súmalo en `ProductRepository.fetchLive()`. Walmart, Liverpool y Cyberpuerta no tienen API
pública gratuita (requieren convenio de afiliados o scraping, que va contra sus términos).
