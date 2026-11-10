package com.example.feature.checkout.data.supabase.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO для таблицы orders. Поля совпадают с реальной схемой Supabase.
 */
data class OrderInsertDto(
    @SerializedName("buyer_id") val buyerId: Long,
    @SerializedName("status") val status: String = "created",
    @SerializedName("total_amount") val totalAmount: String,
    @SerializedName("currency") val currency: String = "RUB",
    @SerializedName("delivery_code") val deliveryCode: String? = null // <-- добавили
)

/**
 * DTO для вставки order_items.
 */
data class OrderItemInsertDto(
    @SerializedName("order_id") val orderId: Long,
    @SerializedName("product_id") val productId: Long,
    @SerializedName("seller_id") val sellerId: Long,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("unit_price") val unitPrice: String
)

/**
 * Ответ Supabase при вставке (возвращает массив созданных строк).
 */
data class OrderResponseDto(
    @SerializedName("id") val id: Long,
    @SerializedName("buyer_id") val buyerId: Long,
    @SerializedName("status") val status: String,
    @SerializedName("total_amount") val totalAmount: String,
    @SerializedName("delivery_code") val deliveryCode: String? = null // <-- добавили
)