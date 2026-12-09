package com.example.marketplace.ui

import java.text.NumberFormat
import java.util.Locale

private val priceFormat = NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU"))

fun Int.asPrice(): String = "${priceFormat.format(this)} ₽"
