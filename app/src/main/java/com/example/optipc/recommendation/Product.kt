package com.example.optipc.recommendation

import java.util.Locale

// Las 4 áreas de uso que el usuario puede elegir en la encuesta (paso 2).
enum class UseCase { ESCUELA, GAMING, DISENO, STREAMING }

// Tipo de equipo. "label" es el texto que se muestra en pantalla.
enum class DeviceType(val label: String) {
    LAPTOP("Laptop"),
    DESKTOP("Computadora de escritorio")
}

// Rango de precio en pesos. max = null significa "sin límite" (ej. "Más de $35,000").
data class PriceRange(val min: Int, val max: Int?)

// Un equipo del catálogo. Todo lo que el motor necesita saber de él está aquí.
data class Product(
    val id: String,                    // Identificador único (también sirve de "key" en la lista).
    val name: String,                  // Nombre que ve el usuario.
    val type: DeviceType,              // Laptop o escritorio.
    val price: Int,                    // Precio de referencia en MXN (visto en la tienda indicada).
    val store: String,                 // Tienda donde se vio ese precio (ej. "Costco México").
    val url: String?,                  // Página del producto en la tienda; null si no se tiene un enlace
                                       // directo (en ese caso la app abre una búsqueda en Google).
    val cpu: String,                   // Descripción del procesador (texto para mostrar).
    val gpu: String,                   // Descripción de los gráficos (texto para mostrar).
    val ramGb: Int,                    // Memoria RAM en GB (número, para comparar).
    val storageLabel: String,          // Almacenamiento como texto, ej. "512 GB SSD".
    val storageGb: Int,                // Almacenamiento en GB (número, para comparar).
    // Nivel MÁXIMO que el equipo soporta en cada uso, de 0 a 3:
    //  0 = no es adecuado, 1 = nivel básico, 2 = nivel medio, 3 = nivel alto.
    // Se compara con el nivel que el usuario eligió en el paso 3 de la encuesta.
    val capacity: Map<UseCase, Int>,
    // true = el precio se consultó EN VIVO a la tienda en línea hace unos segundos;
    // false = precio de referencia del catálogo local.
    val isLive: Boolean = false
)

// Resultado de evaluar UN equipo contra las respuestas del usuario.
data class Recommendation(
    val product: Product,
    val score: Int,            // Compatibilidad de 0 a 100.
    val pros: List<String>,    // Razones a favor ("Por qué te la recomendamos").
    val cons: List<String>     // Puntos en contra ("A tener en cuenta").
)

// Da formato de dinero: 12500 -> "$12,500 MXN". Locale.US asegura la coma como separador
// de miles sin importar el idioma del teléfono. "\$" es el símbolo $ escrito en Kotlin.
fun Int.toMxn(): String = "\$" + String.format(Locale.US, "%,d", this) + " MXN"
