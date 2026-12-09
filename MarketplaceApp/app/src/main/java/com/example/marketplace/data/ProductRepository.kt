package com.example.marketplace.data

/** Статический репозиторий товаров (задание 2). */
object ProductRepository {

    val products: List<Product> = listOf(
        Product(
            id = "nova_x",
            title = "Смартфон Nova X 256 ГБ, чёрный",
            brand = "Nova",
            category = "Смартфоны",
            description = "6,7″ AMOLED 120 Гц, камера 108 Мп, батарея 5000 мА·ч " +
                "и быстрая зарядка 67 Вт. Официальная гарантия производителя.",
            price = 12_990,
            oldPrice = 19_990,
            rating = 4.8,
            reviewCount = 2_431,
            seller = "ТехноМир",
            sellerRating = 4.9,
            deliveryDays = 1,
            stock = 3,
            installmentMonths = 12,
            cashbackPercent = 5,
            warrantyMonths = 12,
            isOriginal = true,
            emoji = "📱"
        ),
        Product(
            id = "airbook_14",
            title = "Ноутбук AirBook 14 16/512 ГБ",
            brand = "AirBook",
            category = "Ноутбуки",
            description = "Процессор 8 ядер, 16 ГБ оперативной памяти, SSD 512 ГБ " +
                "и экран 2.8K. Лёгкий корпус весом 1,2 кг для работы и учёбы.",
            price = 54_990,
            oldPrice = 64_990,
            rating = 4.7,
            reviewCount = 864,
            seller = "DigitalStore",
            sellerRating = 4.8,
            deliveryDays = 2,
            stock = 7,
            installmentMonths = 24,
            cashbackPercent = 3,
            warrantyMonths = 24,
            isOriginal = true,
            emoji = "💻"
        ),
        Product(
            id = "soundpods_pro",
            title = "Наушники SoundPods Pro 2",
            brand = "SoundPods",
            category = "Аудио",
            description = "Активное шумоподавление, 30 часов работы с кейсом, " +
                "защита IPX4 и быстрая зарядка USB-C.",
            price = 8_990,
            oldPrice = 11_990,
            rating = 4.6,
            reviewCount = 5_120,
            seller = "AudioLab",
            sellerRating = 4.7,
            deliveryDays = 1,
            stock = 15,
            installmentMonths = 6,
            cashbackPercent = 2,
            warrantyMonths = 12,
            isOriginal = true,
            emoji = "🎧"
        ),
        Product(
            id = "fitband_s2",
            title = "Умные часы FitBand S2",
            brand = "FitBand",
            category = "Гаджеты",
            description = "AMOLED-экран, пульсометр, кислород в крови и 14 дней " +
                "автономной работы. Совместимы с Android и iOS.",
            price = 4_990,
            oldPrice = 6_990,
            rating = 4.5,
            reviewCount = 1_876,
            seller = "ТехноМир",
            sellerRating = 4.9,
            deliveryDays = 3,
            stock = 0,
            installmentMonths = null,
            cashbackPercent = 4,
            warrantyMonths = 12,
            isOriginal = true,
            emoji = "⌚"
        ),
        Product(
            id = "barista_home",
            title = "Кофемашина Barista Home",
            brand = "Barista",
            category = "Бытовая техника",
            description = "15 бар, автоматическое вспенивание молока и капучинатор. " +
                "Готовит эспрессо, американо и капучино одной кнопкой.",
            price = 24_990,
            oldPrice = 29_990,
            rating = 4.9,
            reviewCount = 431,
            seller = "HomeMarket",
            sellerRating = 4.6,
            deliveryDays = 4,
            stock = 12,
            installmentMonths = 12,
            cashbackPercent = 2,
            warrantyMonths = 24,
            isOriginal = false,
            emoji = "☕"
        ),
        Product(
            id = "cleanbot_v5",
            title = "Робот-пылесос CleanBot V5",
            brand = "CleanBot",
            category = "Бытовая техника",
            description = "Сухая и влажная уборка, построение карты помещения, " +
                "управление со смартфона и возврат на базу.",
            price = 17_990,
            oldPrice = null,
            rating = 4.4,
            reviewCount = 958,
            seller = "HomeMarket",
            sellerRating = 4.6,
            deliveryDays = 5,
            stock = 24,
            installmentMonths = 24,
            cashbackPercent = 1,
            warrantyMonths = 12,
            isOriginal = true,
            emoji = "🧹"
        ),
        Product(
            id = "keypro_k7",
            title = "Клавиатура KeyPro K7 RGB",
            brand = "KeyPro",
            category = "Аксессуары",
            description = "Механические переключатели, подсветка RGB, " +
                "подключение по Bluetooth и USB-C. Раскладка RU/EN.",
            price = 3_490,
            oldPrice = 4_990,
            rating = 4.3,
            reviewCount = 312,
            seller = "DigitalStore",
            sellerRating = 4.8,
            deliveryDays = 2,
            stock = 41,
            installmentMonths = null,
            cashbackPercent = 0,
            warrantyMonths = 6,
            isOriginal = true,
            emoji = "⌨️"
        )
    )

    fun getById(id: String): Product? = products.firstOrNull { it.id == id }
}
