package com.example.optipc.recommendation

// CATÁLOGO AMPLIADO: equipos extra para que la app tenga buenas recomendaciones aun sin la
// API de Mercado Libre. Se suma a ProductCatalog.products (ver el final de ese archivo).
//
// IMPORTANTE (léelo antes de presentar el proyecto):
//  - Los MODELOS y especificaciones son de líneas reales que se venden en México, pero los
//    PRECIOS son ESTIMACIONES aproximadas (no se consultaron uno por uno en las tiendas).
//    Por eso la tienda aparece como "Tiendas de México (aprox.)" y no se inventan enlaces:
//    el botón "Ver precio actual en tienda" abre una búsqueda en Google con el nombre del equipo.
//  - "capacity" (nivel 0 a 3 por uso) es una estimación basada en procesador, GPU y RAM,
//    con los mismos criterios que el catálogo original y que CapacityEstimator.
//  - Para corregir un precio o una especificación basta con editar la línea del equipo.
internal object CatalogExtra {

    private const val STORE = "Tiendas de México (aprox.)"
    private val LAPTOP = DeviceType.LAPTOP
    private val DESKTOP = DeviceType.DESKTOP

    // Capacidad en este orden: escuela, videojuegos, diseño, streaming (cada una de 0 a 3).
    private fun caps(escuela: Int, juegos: Int, diseno: Int, streaming: Int) = mapOf(
        UseCase.ESCUELA to escuela,
        UseCase.GAMING to juegos,
        UseCase.DISENO to diseno,
        UseCase.STREAMING to streaming
    )

    // Atajo para no repetir los campos que son iguales en todos (tienda y enlace).
    private fun item(
        id: String, name: String, type: DeviceType, price: Int,
        cpu: String, gpu: String, ramGb: Int, storageGb: Int, capacity: Map<UseCase, Int>
    ) = Product(
        id = id, name = name, type = type, price = price,
        store = STORE, url = null,
        cpu = cpu, gpu = gpu, ramGb = ramGb,
        storageLabel = if (storageGb >= 1024) "${storageGb / 1024} TB SSD" else "$storageGb GB SSD",
        storageGb = storageGb,
        capacity = capacity
    )

    private const val INTEL_IGPU = "Gráficos integrados Intel"
    private const val AMD_IGPU = "Gráficos integrados AMD Radeon"

    val products: List<Product> = listOf(

        // ================= LAPTOPS · hasta $10,000 =================
        item("x_lap_acer_aspire3_r3", "Acer Aspire 3 15.6\" Ryzen 3 7320U", LAPTOP, 6_999,
            "AMD Ryzen 3 7320U", AMD_IGPU, 8, 256, caps(2, 0, 1, 0)),
        item("x_lap_hp_15_i3", "HP 15 Core i3-1315U", LAPTOP, 7_299,
            "Intel Core i3-1315U", INTEL_IGPU, 8, 256, caps(2, 0, 1, 0)),
        item("x_lap_vivobook_go_i3", "ASUS Vivobook Go 15 Core i3-N305", LAPTOP, 8_299,
            "Intel Core i3-N305", INTEL_IGPU, 8, 512, caps(2, 0, 1, 0)),
        item("x_lap_ideapad_slim3_r5", "Lenovo IdeaPad Slim 3 Ryzen 5 7520U", LAPTOP, 9_499,
            "AMD Ryzen 5 7520U", AMD_IGPU, 8, 512, caps(2, 0, 1, 1)),

        // ================= LAPTOPS · $10,000 a $20,000 =================
        item("x_lap_aspire7_1650", "Acer Aspire 7 Core i5-12450H GTX 1650", LAPTOP, 11_499,
            "Intel Core i5-12450H", "NVIDIA GeForce GTX 1650 (4 GB)", 16, 512, caps(3, 1, 1, 1)),
        item("x_lap_hp_15_i5_16", "HP 15 Core i5-1334U 16 GB", LAPTOP, 11_999,
            "Intel Core i5-1334U", INTEL_IGPU, 16, 512, caps(3, 0, 1, 1)),
        item("x_lap_hp_15_r7", "HP 15 Ryzen 7 5700U", LAPTOP, 12_999,
            "AMD Ryzen 7 5700U", AMD_IGPU, 16, 512, caps(3, 0, 1, 1)),
        item("x_lap_vivobook15_i5", "ASUS Vivobook 15 Core i5-13420H", LAPTOP, 13_999,
            "Intel Core i5-13420H", INTEL_IGPU, 16, 512, caps(3, 0, 2, 1)),
        item("x_lap_macbook_air_m1", "Apple MacBook Air 13 pulgadas M1", LAPTOP, 14_999,
            "Apple M1", "GPU integrada del chip M1", 8, 256, caps(3, 0, 2, 1)),
        item("x_lap_aspire5_i7", "Acer Aspire 5 Core i7-1355U", LAPTOP, 16_499,
            "Intel Core i7-1355U", INTEL_IGPU, 16, 1024, caps(3, 0, 2, 1)),
        item("x_lap_thinkpad_e14", "Lenovo ThinkPad E14 Gen 5 Core i5-1335U", LAPTOP, 17_499,
            "Intel Core i5-1335U", INTEL_IGPU, 16, 512, caps(3, 0, 1, 1)),
        item("x_lap_ideapad_slim5_r7", "Lenovo IdeaPad Slim 5 Ryzen 7 8845HS", LAPTOP, 17_999,
            "AMD Ryzen 7 8845HS", "Gráficos integrados AMD Radeon 780M", 16, 512, caps(3, 1, 2, 2)),
        item("x_lap_victus_2050", "HP Victus 15 Ryzen 5 RTX 2050", LAPTOP, 17_999,
            "AMD Ryzen 5 8645HS", "NVIDIA GeForce RTX 2050", 16, 512, caps(3, 1, 1, 1)),
        item("x_lap_nitro_v15_4050", "Acer Nitro V 15 Ryzen 5 RTX 4050", LAPTOP, 19_999,
            "AMD Ryzen 5 7535HS", "NVIDIA GeForce RTX 4050 (6 GB)", 16, 512, caps(3, 2, 2, 2)),

        // ================= LAPTOPS · $20,000 a $35,000 =================
        item("x_lap_msi_thin15_4050", "MSI Thin 15 Core i5-13420H RTX 4050", LAPTOP, 21_999,
            "Intel Core i5-13420H", "NVIDIA GeForce RTX 4050 (6 GB)", 16, 512, caps(3, 2, 2, 2)),
        item("x_lap_macbook_air_m4_256", "Apple MacBook Air 13 pulgadas M4 (256 GB)", LAPTOP, 23_999,
            "Apple M4", "GPU integrada del chip M4", 16, 256, caps(3, 0, 2, 1)),
        item("x_lap_nitro_v16_4060", "Acer Nitro V 16 Ryzen 7 RTX 4060", LAPTOP, 24_999,
            "AMD Ryzen 7 8845HS", "NVIDIA GeForce RTX 4060 (8 GB)", 16, 512, caps(3, 2, 2, 2)),
        item("x_lap_yoga7_r7", "Lenovo Yoga 7 2 en 1 Ryzen 7 8840HS", LAPTOP, 24_999,
            "AMD Ryzen 7 8840HS", "Gráficos integrados AMD Radeon 780M", 16, 1024, caps(3, 1, 2, 1)),
        item("x_lap_tuf_f15_4060", "ASUS TUF Gaming F15 Core i7 RTX 4060", LAPTOP, 27_999,
            "Intel Core i7-13620H", "NVIDIA GeForce RTX 4060 (8 GB)", 16, 1024, caps(3, 2, 2, 2)),
        item("x_lap_zenbook14_oled", "ASUS Zenbook 14 OLED Core Ultra 7", LAPTOP, 29_999,
            "Intel Core Ultra 7 155H", "Gráficos integrados Intel Arc", 16, 1024, caps(3, 1, 2, 2)),
        item("x_lap_loq_5060", "Lenovo LOQ 15 Core i7 RTX 5060", LAPTOP, 31_999,
            "Intel Core i7-13650HX", "NVIDIA GeForce RTX 5060 (8 GB)", 16, 1024, caps(3, 2, 2, 2)),
        item("x_lap_vivobook_pro15", "ASUS Vivobook Pro 15 OLED Core i7 RTX 4050", LAPTOP, 31_999,
            "Intel Core i7-13700H", "NVIDIA GeForce RTX 4050 (6 GB)", 32, 1024, caps(3, 2, 3, 3)),
        item("x_lap_macbook_air_m4_15", "Apple MacBook Air 15 pulgadas M4", LAPTOP, 33_999,
            "Apple M4", "GPU integrada del chip M4", 16, 512, caps(3, 0, 2, 1)),

        // ================= LAPTOPS · más de $35,000 =================
        item("x_lap_macbook_pro14_m4", "Apple MacBook Pro 14 pulgadas M4", LAPTOP, 39_999,
            "Apple M4", "GPU integrada del chip M4", 16, 512, caps(3, 1, 3, 2)),
        item("x_lap_omen_5070", "HP OMEN 16 Ryzen 7 RTX 5070", LAPTOP, 41_999,
            "AMD Ryzen 7 8845HS", "NVIDIA GeForce RTX 5070 (8 GB)", 16, 1024, caps(3, 3, 3, 3)),
        item("x_lap_xps14_4050", "Dell XPS 14 Core Ultra 7 RTX 4050", LAPTOP, 52_999,
            "Intel Core Ultra 7 155H", "NVIDIA GeForce RTX 4050 (6 GB)", 32, 1024, caps(3, 2, 3, 3)),
        item("x_lap_macbook_pro14_m4pro", "Apple MacBook Pro 14 pulgadas M4 Pro", LAPTOP, 54_999,
            "Apple M4 Pro", "GPU integrada del chip M4 Pro", 24, 512, caps(3, 1, 3, 3)),
        item("x_lap_legion_5070ti", "Lenovo Legion Pro 5i Core Ultra 9 RTX 5070 Ti", LAPTOP, 59_999,
            "Intel Core Ultra 9 275HX", "NVIDIA GeForce RTX 5070 Ti (12 GB)", 32, 1024, caps(3, 3, 3, 3)),
        item("x_lap_rog_strix_5080", "ASUS ROG Strix G16 Core Ultra 9 RTX 5080", LAPTOP, 74_999,
            "Intel Core Ultra 9 275HX", "NVIDIA GeForce RTX 5080 (16 GB)", 32, 2048, caps(3, 3, 3, 3)),
        item("x_lap_macbook_pro16_m4max", "Apple MacBook Pro 16 pulgadas M4 Max", LAPTOP, 94_999,
            "Apple M4 Max", "GPU integrada del chip M4 Max", 36, 1024, caps(3, 1, 3, 3)),

        // ================= ESCRITORIO · hasta $10,000 =================
        item("x_pc_hp_slim_i3", "HP Slim Desktop Core i3-13100", DESKTOP, 8_999,
            "Intel Core i3-13100", INTEL_IGPU, 8, 256, caps(2, 0, 1, 0)),
        item("x_pc_5600g", "PC Armada Ryzen 5 5600G", DESKTOP, 9_799,
            "AMD Ryzen 5 5600G", "Gráficos integrados AMD Radeon Vega 7", 16, 512, caps(3, 1, 1, 1)),
        item("x_pc_gamer_1650", "PC Gamer Ryzen 5 5500 GTX 1650", DESKTOP, 9_999,
            "AMD Ryzen 5 5500", "NVIDIA GeForce GTX 1650 (4 GB)", 16, 512, caps(3, 1, 1, 1)),

        // ================= ESCRITORIO · $10,000 a $20,000 =================
        item("x_pc_gamer_5500_6600", "PC Gamer Ryzen 5 5500 RX 6600", DESKTOP, 11_499,
            "AMD Ryzen 5 5500", "AMD Radeon RX 6600 (8 GB)", 16, 512, caps(3, 2, 2, 2)),
        item("x_pc_ideacentre_i5", "Lenovo IdeaCentre 3 Core i5-12400", DESKTOP, 11_999,
            "Intel Core i5-12400", INTEL_IGPU, 16, 512, caps(3, 0, 1, 1)),
        item("x_pc_mac_mini_m4", "Apple Mac mini M4", DESKTOP, 13_499,
            "Apple M4", "GPU integrada del chip M4", 16, 256, caps(3, 0, 2, 2)),
        item("x_pc_acer_aspire_tc", "Acer Aspire TC Core i5-13400", DESKTOP, 13_499,
            "Intel Core i5-13400", INTEL_IGPU, 16, 512, caps(3, 0, 1, 1)),
        item("x_pc_beelink_ser8", "Mini PC Beelink SER8 Ryzen 7 8845HS", DESKTOP, 14_999,
            "AMD Ryzen 7 8845HS", "Gráficos integrados AMD Radeon 780M", 32, 1024, caps(3, 1, 2, 2)),
        item("x_pc_gamer_rx6600", "PC Gamer Ryzen 5 5600 RX 6600", DESKTOP, 14_999,
            "AMD Ryzen 5 5600", "AMD Radeon RX 6600 (8 GB)", 16, 512, caps(3, 2, 2, 2)),
        item("x_pc_gamer_3060", "PC Gamer Core i5-12400F RTX 3060", DESKTOP, 17_999,
            "Intel Core i5-12400F", "NVIDIA GeForce RTX 3060 (12 GB)", 16, 1024, caps(3, 2, 2, 2)),
        item("x_pc_hp_aio_24", "HP All-in-One 24 Core i5-1335U", DESKTOP, 17_999,
            "Intel Core i5-1335U", INTEL_IGPU, 16, 512, caps(3, 0, 1, 1)),
        item("x_pc_dell_inspiron_i7", "Dell Inspiron Desktop Core i7-13700", DESKTOP, 19_499,
            "Intel Core i7-13700", INTEL_IGPU, 16, 1024, caps(3, 0, 2, 1)),

        // ================= ESCRITORIO · $20,000 a $35,000 =================
        item("x_pc_mac_mini_m4_24", "Apple Mac mini M4 (24 GB)", DESKTOP, 22_999,
            "Apple M4", "GPU integrada del chip M4", 24, 512, caps(3, 0, 2, 2)),
        item("x_pc_gamer_5060ti", "PC Gamer Ryzen 5 7600 RTX 5060 Ti", DESKTOP, 23_499,
            "AMD Ryzen 5 7600", "NVIDIA GeForce RTX 5060 Ti (16 GB)", 16, 1024, caps(3, 3, 2, 2)),
        item("x_pc_imac_24_m4", "Apple iMac 24 pulgadas M4", DESKTOP, 32_999,
            "Apple M4", "GPU integrada del chip M4", 16, 256, caps(3, 0, 2, 2)),
        item("x_pc_hp_z2_a2000", "HP Z2 Tower G9 Core i7 RTX A2000", DESKTOP, 32_999,
            "Intel Core i7-14700", "NVIDIA RTX A2000 (12 GB)", 32, 1024, caps(3, 1, 3, 3)),
        item("x_pc_gamer_4070s", "PC Gamer Core i5-14600KF RTX 4070 Super", DESKTOP, 33_999,
            "Intel Core i5-14600KF", "NVIDIA GeForce RTX 4070 Super (12 GB)", 32, 1024, caps(3, 3, 3, 3)),
        item("x_pc_creator_r9", "PC Creador Ryzen 9 7900X RTX 4060 Ti", DESKTOP, 34_499,
            "AMD Ryzen 9 7900X", "NVIDIA GeForce RTX 4060 Ti (16 GB)", 32, 2048, caps(3, 2, 3, 3)),

        // ================= ESCRITORIO · más de $35,000 =================
        item("x_pc_mac_mini_m4pro", "Apple Mac mini M4 Pro", DESKTOP, 38_999,
            "Apple M4 Pro", "GPU integrada del chip M4 Pro", 24, 512, caps(3, 1, 3, 3)),
        item("x_pc_gamer_5070", "PC Gamer Ryzen 7 7700 RTX 5070", DESKTOP, 41_999,
            "AMD Ryzen 7 7700", "NVIDIA GeForce RTX 5070 (12 GB)", 32, 1024, caps(3, 3, 3, 3)),
        item("x_pc_gamer_5070ti", "PC Gamer Ryzen 7 9800X3D RTX 5070 Ti", DESKTOP, 56_999,
            "AMD Ryzen 7 9800X3D", "NVIDIA GeForce RTX 5070 Ti (16 GB)", 32, 2048, caps(3, 3, 3, 3)),
        item("x_pc_mac_studio_m4max", "Apple Mac Studio M4 Max", DESKTOP, 62_999,
            "Apple M4 Max", "GPU integrada del chip M4 Max", 36, 512, caps(3, 1, 3, 3)),
        item("x_pc_gamer_5080", "PC Gamer Core Ultra 9 285K RTX 5080", DESKTOP, 84_999,
            "Intel Core Ultra 9 285K", "NVIDIA GeForce RTX 5080 (16 GB)", 64, 2048, caps(3, 3, 3, 3))
    )
}
