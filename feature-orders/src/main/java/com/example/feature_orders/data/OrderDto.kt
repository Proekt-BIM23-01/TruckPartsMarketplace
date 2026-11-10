package com.example.feature_orders.data

import com.google.gson.annotations.SerializedName

data class OrderDto(
    @SerializedName("id") val id: Long,
    @SerializedName("buyer_id") val buyerId: Long,
    @SerializedName("status") val status: String,
    @SerializedName("total_amount") val totalAmount: String,
    @SerializedName("currency") val currency: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("delivery_code") val deliveryCode: String? = null // <-- добавили
)

data class OrderItemDto(
    @SerializedName("id") val id: Long,
    @SerializedName("order_id") val orderId: Long,
    @SerializedName("product_id") val productId: Long,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("unit_price") val unitPrice: String
)