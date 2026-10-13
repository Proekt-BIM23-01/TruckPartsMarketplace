package com.example.feature.checkout.data.dto

import com.google.gson.annotations.SerializedName

/**
 * Тело запроса на оплату. Отправляется на сервер.
 * Здесь мы описываем ТОЛЬКО то, что реально уходит по сети.
 */
data class CheckoutRequest(
    @SerializedName("items")
    val items: List<CheckoutItemDto>,

    @SerializedName("total_amount")
    val totalAmount: String,        // BigDecimal как строка — безопаснее для JSON

    @SerializedName("client_timestamp")
    val clientTimestamp: Long
)

data class CheckoutItemDto(
    @SerializedName("product_id")
    val productId: Long,

    @SerializedName("article")
    val article: String,

    @SerializedName("quantity")
    val quantity: Int,

    @SerializedName("price")
    val price: String
)