package com.example.optipc.favorites

import com.example.optipc.recommendation.ProductCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductJsonTest {

    @Test fun roundTripKeepsEveryCatalogProduct() {
        // Incluye productos con url nula (Mercado Libre) y con url (Costco, Walmart...).
        val original = ProductCatalog.products.mapIndexed { i, p -> FavoriteItem(p, 1_700_000_000_000L + i) }
        val restored = ProductJson.decode(ProductJson.encode(original))
        assertEquals(original, restored)
    }

    @Test fun liveFlagSurvives() {
        val live = ProductCatalog.products.first().copy(isLive = true)
        val restored = ProductJson.decode(ProductJson.encode(listOf(FavoriteItem(live, 5L))))
        assertTrue(restored.single().product.isLive)
    }

    @Test fun corruptedOrEmptyTextGivesEmptyList() {
        assertEquals(emptyList<FavoriteItem>(), ProductJson.decode(null))
        assertEquals(emptyList<FavoriteItem>(), ProductJson.decode(""))
        assertEquals(emptyList<FavoriteItem>(), ProductJson.decode("{esto no es json"))
    }
}
