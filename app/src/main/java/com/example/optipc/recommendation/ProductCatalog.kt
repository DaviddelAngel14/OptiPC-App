package com.example.optipc.recommendation

// CATÁLOGO DE EQUIPOS REALES que se venden en tiendas de México.
// Los modelos, especificaciones y precios se tomaron de las páginas de las tiendas
// (Amazon México, Mercado Libre, Costco, Walmart, Liverpool, Cyberpuerta) consultadas en 2026.
//
// IMPORTANTE:
//  - Los precios son de REFERENCIA y cambian seguido (ofertas, Buen Fin, existencias).
//    Algunos equipos pueden estar agotados. La app avisa esto al usuario y le permite abrir la tienda.
//  - "capacity" (qué tan bien rinde cada equipo en cada uso) NO viene de las tiendas: es una
//    ESTIMACIÓN basada en el procesador, la tarjeta gráfica y la RAM. Puedes ajustarla si lo ves necesario.
//  - Los equipos de ESTA lista tienen precio visto en la tienda indicada. Los de CatalogExtra.kt
//    (id que empieza con "x_") tienen precio ESTIMADO y se muestran como "Tiendas de México (aprox.)".
//  - Para actualizar el catálogo basta con editar estas listas; el motor no cambia.
object ProductCatalog {

    // Aviso que se muestra al final de la pantalla de resultados.
    const val PRICE_NOTE =
        "Precios de referencia vistos en tiendas de México. Cambian con frecuencia y algunos equipos " +
            "pueden estar agotados: confirma el precio y la disponibilidad en la tienda antes de comprar."

    // Atajo para escribir la capacidad de cada equipo en las 4 áreas de uso, en este orden:
    // escuela, videojuegos, diseño, streaming (cada una de 0 a 3).
    private fun caps(escuela: Int, juegos: Int, diseno: Int, streaming: Int) = mapOf(
        UseCase.ESCUELA to escuela,
        UseCase.GAMING to juegos,
        UseCase.DISENO to diseno,
        UseCase.STREAMING to streaming
    )

    val products: List<Product> = listOf(

        // ===================== LAPTOPS =====================
        // Laptop económica para escuela. Precio visto en Amazon México.
        Product(
            id = "lap_dell_i5", name = "Dell Laptop 15.6 pulgadas Core i5-1334U", type = DeviceType.LAPTOP, price = 8_499,
            store = "Amazon México", url = null,
            cpu = "Intel Core i5-1334U", gpu = "Gráficos integrados Intel",
            ramGb = 8, storageLabel = "512 GB SSD", storageGb = 512,
            capacity = caps(escuela = 2, juegos = 0, diseno = 1, streaming = 0)
        ),

        // Laptop de oficina/escuela con 16 GB de RAM. Precio visto en Mercado Libre.
        Product(
            id = "lap_lenovo_v14", name = "Lenovo V14 G4 Ryzen 5", type = DeviceType.LAPTOP, price = 11_029,
            store = "Mercado Libre", url = null,
            cpu = "AMD Ryzen 5", gpu = "Gráficos integrados AMD Radeon",
            ramGb = 16, storageLabel = "512 GB SSD", storageGb = 512,
            capacity = caps(escuela = 3, juegos = 0, diseno = 1, streaming = 1)
        ),

        // Laptop gamer de entrada (RTX 3050). Precio visto en Mercado Libre.
        Product(
            id = "lap_loq_3050", name = "Lenovo LOQ RTX 3050 Ryzen 5", type = DeviceType.LAPTOP, price = 19_999,
            store = "Mercado Libre", url = null,
            cpu = "AMD Ryzen 5", gpu = "NVIDIA GeForce RTX 3050",
            ramGb = 8, storageLabel = "512 GB SSD", storageGb = 512,
            capacity = caps(escuela = 3, juegos = 1, diseno = 1, streaming = 1)
        ),

        // Laptop gamer de gama media (RTX 5050, 24 GB de RAM). Precio visto vía NVIDIA Marketplace (Cyberpuerta).
        Product(
            id = "lap_loq_5050", name = "Lenovo LOQ 15IRX10 RTX 5050", type = DeviceType.LAPTOP, price = 22_109,
            store = "Cyberpuerta (NVIDIA Marketplace)",
            url = "https://marketplace.nvidia.com/es-mx/consumer/gaming-laptops/laptop-gamer-lenovo-loq-15irx10-15-6-1920x1080-full-hd-intel-core-i5-13450hx-nvidia-geforce-rtx-5050-24gb-512gb-ssd-windows-11-home-ingl-s",
            cpu = "Intel Core i5-13450HX", gpu = "NVIDIA GeForce RTX 5050",
            ramGb = 24, storageLabel = "512 GB SSD", storageGb = 512,
            capacity = caps(escuela = 3, juegos = 2, diseno = 2, streaming = 2)
        ),

        // Laptop ligera, silenciosa y con mucha batería. Precio visto en Costco México.
        Product(
            id = "lap_macbook_air_m4", name = "Apple MacBook Air 13 pulgadas M4", type = DeviceType.LAPTOP, price = 28_999,
            store = "Costco México",
            url = "https://www.costco.com.mx/Electronicos/Apple/Mac/Apple-MacBook-Air-13-Chip-M4-512GB-Plata/p/693493",
            cpu = "Apple M4", gpu = "GPU integrada del chip M4",
            ramGb = 16, storageLabel = "512 GB SSD", storageGb = 512,
            capacity = caps(escuela = 3, juegos = 0, diseno = 2, streaming = 1)
        ),

        // Laptop gamer/creadores con 32 GB de RAM (RTX 5060). Precio visto en Walmart México.
        Product(
            id = "lap_nitro_5060", name = "Acer Nitro V 15 Core i9 RTX 5060", type = DeviceType.LAPTOP, price = 34_999,
            store = "Walmart México",
            url = "https://www.walmart.com.mx/ip/Laptop-Gamer-ACER-Nitro-V-15-Nvidia-GeForce-RTX-5060-8GB-Intel-Core-i9-13900H-32GB-SSD-512GB-Pantalla-15-6-IPS-FHD-165Hz-Windows-11-Teclado-Ingles/00070452115115",
            cpu = "Intel Core i9-13900H", gpu = "NVIDIA GeForce RTX 5060 (8 GB)",
            ramGb = 32, storageLabel = "512 GB SSD", storageGb = 512,
            capacity = caps(escuela = 3, juegos = 2, diseno = 3, streaming = 3)
        ),

        // ===================== ESCRITORIO =====================

        // Mini PC muy económica y compacta. Precio visto en Mercado Libre.
        Product(
            id = "pc_acemagic_w1", name = "Mini PC Acemagic W1 Ryzen 7", type = DeviceType.DESKTOP, price = 8_415,
            store = "Mercado Libre", url = null,
            cpu = "AMD Ryzen 7 H 255", gpu = "Gráficos integrados AMD Radeon",
            ramGb = 16, storageLabel = "512 GB SSD", storageGb = 512,
            capacity = caps(escuela = 3, juegos = 0, diseno = 2, streaming = 1)
        ),

        // PC de oficina de marca, con teclado y mouse incluidos. Precio visto en Cyberpuerta.
        Product(
            id = "pc_thinkcentre_neo30s", name = "Lenovo ThinkCentre neo 30s Gen 5", type = DeviceType.DESKTOP, price = 19_149,
            store = "Cyberpuerta",
            url = "https://www.cyberpuerta.mx/Computadoras/PC-s-de-Escritorio/Computadora-Lenovo-ThinkCentre-Neo-30s-Gen-5-Intel-Core-i5-13420H-16GB-512GB-SSD-Wi-Fi-Windows-11-Pro.html",
            cpu = "Intel Core i5-13420H", gpu = "Gráficos integrados Intel",
            ramGb = 16, storageLabel = "512 GB SSD", storageGb = 512,
            capacity = caps(escuela = 3, juegos = 0, diseno = 1, streaming = 1)
        ),

        // PC gamer de gama media (RTX 5060). Precio visto en Cyberpuerta.
        Product(
            id = "pc_xtreme_5060", name = "Xtreme PC Gaming Ryzen 5 5600X RTX 5060", type = DeviceType.DESKTOP, price = 19_139,
            store = "Cyberpuerta",
            url = "https://www.cyberpuerta.mx/Computadoras/PC-s-de-Escritorio/Computadora-Gamer-Xtreme-PC-Gaming-CM-05505-AMD-Ryzen-5-5600X-NVIDIA-GeForce-RTX-5060-16GB-1TB-SSD-Wi-Fi-Windows-11-Prueba.html",
            cpu = "AMD Ryzen 5 5600X", gpu = "NVIDIA GeForce RTX 5060",
            ramGb = 16, storageLabel = "1 TB SSD", storageGb = 1024,
            capacity = caps(escuela = 3, juegos = 2, diseno = 2, streaming = 2)
        ),

        // PC gamer de gama alta-media (RTX 5060 Ti, 32 GB). Precio visto en Liverpool.
        Product(
            id = "pc_xtreme_5060ti", name = "Xtreme PC Gaming Ryzen 7 RTX 5060 Ti", type = DeviceType.DESKTOP, price = 34_199,
            store = "Liverpool", url = null,
            cpu = "AMD Ryzen 7", gpu = "NVIDIA GeForce RTX 5060 Ti",
            ramGb = 32, storageLabel = "1 TB SSD", storageGb = 1024,
            capacity = caps(escuela = 3, juegos = 3, diseno = 3, streaming = 3)
        )
    ) + CatalogExtra.products // Equipos adicionales (ver CatalogExtra.kt).
}
