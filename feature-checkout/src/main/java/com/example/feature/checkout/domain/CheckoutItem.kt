package com.example.feature.checkout.domain

import java.math.BigDecimal

/**
 * Модель товара, который пользователь собирается оплатить.
 * Приходит из корзины (или из предыдущего экрана).
 */
data class CheckoutItem(
    val productId: Long,
    val article: String,
    val name: String,
    val price: BigDecimal,
    val quantity: Int
) {
    val totalPrice: BigDecimal
        get() = price.multiply(BigDecimal(quantity))
}