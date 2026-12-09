package com.example.marketplace.data

/**
 * Модель товара маркетплейса.
 * Дополнительные поля: бренд, рейтинг продавца, рассрочка, кэшбэк,
 * гарантия, оригинальность, срок доставки и остаток на складе.
 */
data class Product(
    val id: String,
    val title: String,
    val brand: String,
    val category: String,
    val description: String,
    val price: Int,
    val oldPrice: Int? = null,
    val rating: Double,
    val reviewCount: Int,
    val seller: String,
    val sellerRating: Double,
    val deliveryDays: Int,
    val stock: Int,
    val installmentMonths: Int? = null,
    val cashbackPercent: Int = 0,
    val warrantyMonths: Int,
    val isOriginal: Boolean,
    val emoji: String
) {
    val discountPercent: Int?
        get() = oldPrice
            ?.takeIf { it > price }
            ?.let { ((it - price) * 100.0 / it).toInt() }

    val installmentPerMonth: Int?
        get() = installmentMonths?.let { price / it }

    val inStock: Boolean
        get() = stock > 0
}
