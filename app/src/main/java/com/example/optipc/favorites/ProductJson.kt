package com.example.optipc.favorites

import com.example.optipc.recommendation.DeviceType
import com.example.optipc.recommendation.Product
import com.example.optipc.recommendation.UseCase
import org.json.JSONArray
import org.json.JSONObject

// Un favorito: el equipo tal como estaba al guardarlo + cuándo se guardó.
// Se guarda el Product COMPLETO (no solo su id) porque los equipos que vienen en vivo de
// Mercado Libre no existen en el catálogo local y no se podrían reconstruir después.
data class FavoriteItem(val product: Product, val savedAt: Long)

// Convierte favoritos a texto JSON y de regreso (para guardarlos en el teléfono).
object ProductJson {

    fun encode(items: List<FavoriteItem>): String {
        val arr = JSONArray()
        items.forEach { fav ->
            val p = fav.product
            arr.put(
                JSONObject()
                    .put("id", p.id)
                    .put("name", p.name)
                    .put("type", p.type.name)
                    .put("price", p.price)
                    .put("store", p.store)
                    .put("url", p.url ?: JSONObject.NULL)
                    .put("cpu", p.cpu)
                    .put("gpu", p.gpu)
                    .put("ramGb", p.ramGb)
                    .put("storageLabel", p.storageLabel)
                    .put("storageGb", p.storageGb)
                    .put("capacity", JSONObject().also { o -> p.capacity.forEach { (k, v) -> o.put(k.name, v) } })
                    .put("isLive", p.isLive)
                    .put("savedAt", fav.savedAt)
            )
        }
        return arr.toString()
    }

    // Si el texto está dañado devuelve lo que se pudo leer (nunca truena la app).
    fun decode(json: String?): List<FavoriteItem> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    runCatching { add(decodeOne(arr.getJSONObject(i))) }
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun decodeOne(o: JSONObject): FavoriteItem {
        val cap = o.getJSONObject("capacity")
        val product = Product(
            id = o.getString("id"),
            name = o.getString("name"),
            type = DeviceType.valueOf(o.getString("type")),
            price = o.getInt("price"),
            store = o.getString("store"),
            url = if (o.isNull("url")) null else o.getString("url"),
            cpu = o.getString("cpu"),
            gpu = o.getString("gpu"),
            ramGb = o.getInt("ramGb"),
            storageLabel = o.getString("storageLabel"),
            storageGb = o.getInt("storageGb"),
            capacity = UseCase.entries.associateWith { cap.optInt(it.name, 0) },
            isLive = o.optBoolean("isLive", false)
        )
        return FavoriteItem(product, o.optLong("savedAt", 0L))
    }
}
