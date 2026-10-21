package com.example.feature.checkout.domain

/**
 * Абстракция над источником данных для оплаты.
 * UI и ViewModel зависят только от этого интерфейса, а не от Retrofit/Fake.
 */
interface CheckoutRepository {
    suspend fun submitOrder(items: List<CheckoutItem>): CheckoutResult

    /**
     * Отправляет заказ с платёжным токеном от SDK ЮKassa.
     */
    suspend fun submitOrderWithToken(
        items: List<CheckoutItem>,
        paymentToken: String
    ): CheckoutResult
}
