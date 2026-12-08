package com.example.optipc.recommendation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Protege el catálogo local: si al editarlo se repite un id o se escribe un nivel
// fuera de 0..3, estas pruebas fallan antes de que el error llegue a la app.
class ProductCatalogTest {

    private val all = ProductCatalog.products

    @Test fun catalogHasAtLeastFiftyProducts() {
        assertTrue("Hay ${all.size} equipos", all.size >= 50)
    }

    @Test fun idsAreUnique() {
        assertEquals(all.size, all.map { it.id }.toSet().size)
    }

    @Test fun capacitiesCoverEveryUseAndStayInRange() {
        all.forEach { p ->
            assertEquals("${p.id} debe tener los 4 usos", UseCase.entries.toSet(), p.capacity.keys)
            p.capacity.values.forEach { assertTrue("${p.id}: nivel fuera de 0..3", it in 0..3) }
        }
    }

    @Test fun numbersAreSensible() {
        all.forEach { p ->
            assertTrue("${p.id}: precio", p.price > 0)
            assertTrue("${p.id}: RAM", p.ramGb in 4..128)
            assertTrue("${p.id}: almacenamiento", p.storageGb in 128..8192)
        }
    }

    @Test fun bothDeviceTypesAndAppleAreRepresented() {
        assertTrue(all.count { it.type == DeviceType.LAPTOP } >= 20)
        assertTrue(all.count { it.type == DeviceType.DESKTOP } >= 20)
        assertTrue(all.any { it.cpu.startsWith("Apple") })
    }

    @Test fun everyBudgetRangeHasBothTypes() {
        val ranges = listOf(0..10_000, 10_000..20_000, 20_000..35_000, 35_000..Int.MAX_VALUE)
        for (r in ranges) for (t in DeviceType.entries) {
            assertTrue("Sin $t en $r", all.any { it.type == t && it.price in r })
        }
    }
}
