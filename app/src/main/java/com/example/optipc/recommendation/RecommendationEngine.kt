package com.example.optipc.recommendation

// MOTOR DE RECOMENDACIÓN basado en PUNTOS (sistema de reglas).
// Idea: cada equipo del catálogo recibe hasta 100 puntos según qué tan bien cumple lo que
// el usuario contestó. Se muestran hasta 3, los de más puntos. Es fácil de explicar porque cada
// criterio suma puntos de forma visible, y de ajustar cambiando los pesos de abajo.
//
//   Presupuesto ............ 35 puntos
//   Rendimiento (uso+nivel)  30 puntos
//   Memoria RAM ............ 15 puntos
//   Almacenamiento ......... 10 puntos
//   Tipo (laptop/escritorio) 10 puntos
//                           = 100
object RecommendationEngine {

    // Cuántas recomendaciones se muestran.
    private const val MAX_RESULTS = 3

    // Si un equipo NO cumple algo esencial (rendimiento o presupuesto muy excedido), su
    // puntaje nunca pasa de este tope, para que no parezca una buena opción.
    private const val SCORE_CAP_WHEN_INSUFFICIENT = 50

    // PUNTO DE ENTRADA: recibe el perfil del usuario y devuelve las mejores recomendaciones
    // ordenadas de mayor a menor compatibilidad (hasta MAX_RESULTS).
    fun recommend(
        profile: UserProfile,
        catalog: List<Product> = ProductCatalog.products
    ): List<Recommendation> {

        val scored = catalog
            // 1) Filtro duro: si pidió laptop o escritorio, solo se consideran de ese tipo.
            .filter { profile.type == null || it.type == profile.type }
            // 2) Se calcula el puntaje y las razones de cada equipo.
            .map { evaluate(it, profile) }
            // 3) Se ordena por puntaje (mayor primero); en empate gana el más barato.
            .sortedWith(compareByDescending<Recommendation> { it.score }.thenBy { it.product.price })

        // 4) Los equipos que fallan en algo esencial (rendimiento o presupuesto muy excedido)
        //    nunca pasan de SCORE_CAP_WHEN_INSUFFICIENT, así que "más de 50" significa
        //    "no falla en nada esencial". Se prefieren solo esos para no rellenar la lista
        //    con equipos que no sirven. Si NINGUNO cumple, se muestran los más cercanos
        //    (y la pantalla de resultados avisa que no cumplen todo).
        val withoutFailures = scored.filter { it.score > SCORE_CAP_WHEN_INSUFFICIENT }

        // 5) Se toman solo los mejores.
        return (if (withoutFailures.isNotEmpty()) withoutFailures else scored).take(MAX_RESULTS)
    }

    // Evalúa UN equipo contra el perfil: suma puntos y arma las listas de pros y contras.
    private fun evaluate(p: Product, u: UserProfile): Recommendation {
        val pros = mutableListOf<String>()
        val cons = mutableListOf<String>()
        var score = 0
        var insufficient = false // Se vuelve true si falla algo esencial.

        // ---------- 1. PRESUPUESTO (35 pts) ----------
        // Si no hay tope (más de $35,000) se usa Int.MAX_VALUE para que nada lo exceda.
        val max = u.budget.max ?: Int.MAX_VALUE
        when {
            // Más barato que el rango: es buena noticia, pero se da un poco menos que a uno
            // que encaja justo en el rango (30 vs 35).
            p.price < u.budget.min -> {
                score += 30
                pros += "Cuesta menos de lo que pensabas gastar (${p.price.toMxn()})"
            }
            // Dentro del rango: puntos completos.
            p.price <= max -> {
                score += 35
                pros += "Está dentro de tu presupuesto (${p.price.toMxn()})"
            }
            // Se pasa hasta 10% del tope (se usa Long para evitar desbordar el Int): puntos parciales.
            p.price.toLong() <= max.toLong() * 11 / 10 -> {
                score += 18
                cons += "Se pasa un poco de tu presupuesto (${p.price.toMxn()})"
            }
            // Se pasa más de 10%: 0 puntos. Si se pasa más de 20%, además se limita su puntaje final.
            else -> {
                cons += "Está fuera de tu presupuesto (${p.price.toMxn()})"
                if (p.price.toLong() > max.toLong() * 12 / 10) insufficient = true
            }
        }

        // ---------- 2. RENDIMIENTO (30 pts) ----------
        // capacity = nivel máximo que soporta el equipo en el uso elegido (0 a 3).
        // u.level = nivel que el usuario necesita (1 a 3).
        val capacity = p.capacity[u.use] ?: 0
        when {
            // Coincide justo con lo que necesita: puntos completos.
            capacity == u.level -> {
                score += 30
                pros += "Rinde bien para lo que necesitas (${u.useLabel}: ${u.levelLabel})"
            }
            // Le sobra potencia: casi completos (no se da el máximo para no recomendar de más).
            capacity > u.level -> {
                score += 26
                pros += "Tiene potencia de sobra para lo que necesitas"
            }
            // Le falta un nivel: puntos bajos y se marca como insuficiente.
            capacity == u.level - 1 -> {
                score += 10
                cons += "Su rendimiento se queda un poco corto para «${u.levelLabel}»"
                insufficient = true
            }
            // Le faltan dos niveles o más: 0 puntos.
            else -> {
                cons += "Su rendimiento no alcanza para «${u.levelLabel}»"
                insufficient = true
            }
        }

        // ---------- 3. MEMORIA RAM (15 pts) ----------
        when {
            p.ramGb >= u.ramGb -> {
                score += 15
                pros += "Tiene ${p.ramGb} GB de RAM, suficiente para tu multitarea"
            }
            // Tiene la mitad o más de lo pedido (ej. 8 GB cuando pidió 16): puntos parciales.
            p.ramGb * 2 >= u.ramGb -> {
                score += 7
                cons += "Tiene ${p.ramGb} GB de RAM y buscabas ${u.ramGb} GB o más"
            }
            else -> cons += "Tiene solo ${p.ramGb} GB de RAM y buscabas ${u.ramGb} GB o más"
        }

        // ---------- 4. ALMACENAMIENTO (10 pts) ----------
        when {
            p.storageGb >= u.storageGb -> {
                score += 10
                pros += "Almacenamiento de ${p.storageLabel}"
            }
            // Tiene la mitad o más de lo pedido: puntos parciales.
            p.storageGb * 2 >= u.storageGb -> {
                score += 5
                cons += "Trae ${p.storageLabel}, menos de lo que querías"
            }
            else -> cons += "Trae solo ${p.storageLabel}, mucho menos de lo que querías"
        }

        // ---------- 5. TIPO DE EQUIPO (10 pts) ----------
        // El filtro de recommend() ya descartó los que no coinciden, así que todos los que
        // llegan aquí cumplen (o al usuario le daba igual). Siempre suma los 10 puntos.
        score += 10
        if (u.type != null) pros += "Es del tipo que pediste: ${p.type.label.lowercase()}"

        // ---------- TOPE FINAL ----------
        // Si falló algo esencial (rendimiento o presupuesto muy excedido), el puntaje no pasa de 50.
        if (insufficient) score = minOf(score, SCORE_CAP_WHEN_INSUFFICIENT)

        return Recommendation(product = p, score = score, pros = pros, cons = cons)
    }
}
