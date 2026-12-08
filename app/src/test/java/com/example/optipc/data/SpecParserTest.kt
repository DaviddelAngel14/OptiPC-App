package com.example.optipc.data

import com.example.optipc.recommendation.UseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SpecParserTest {

    @Test fun laptopGamer() {
        val s = SpecParser.parse("Laptop Gamer Acer Nitro V 15 Core i9-13900H RTX 5060 32GB RAM 512GB SSD")
        assertEquals(32, s.ramGb)
        assertEquals(512, s.storageGb)
        assertEquals(2, s.gpuTier)
        assertEquals(3, s.cpuTier)
        assertNotNull(s.cpu)
    }

    @Test fun terabyteStorage() {
        val s = SpecParser.parse("PC Gamer Ryzen 5 5600X RTX 5060 Ti 16 GB 1TB SSD")
        assertEquals(16, s.ramGb)
        assertEquals(1024, s.storageGb)
        assertEquals(3, s.gpuTier) // 5060 Ti sube a nivel alto.
    }

    @Test fun macbookIsAppleAndIntegrated() {
        val s = SpecParser.parse("Apple MacBook Air 13 M4 16GB 512GB")
        assertEquals(true, s.isApple)
        assertEquals(0, s.gpuTier)
        assertEquals(16, s.ramGb)
        assertEquals(512, s.storageGb)
    }

    @Test fun unknownCpuIsNull() {
        assertNull(SpecParser.parse("Computadora 8GB 256GB SSD").cpu)
    }

    @Test fun capacityMatchesCatalogCriteria() {
        val s = SpecParser.parse("Lenovo LOQ Ryzen 5 RTX 3050 8GB 512GB SSD")
        val c = CapacityEstimator.estimate(s, 8)
        assertEquals(1, c[UseCase.GAMING])
        assertEquals(3, c[UseCase.ESCUELA])
    }
}
