package com.example.feature.checkout.data.dto

import com.google.gson.annotations.SerializedName

/**
 * Ответ сервера после попытки оплаты.
 */
data class CheckoutResponse(
    @SerializedName("order_id")
    val orderId: String,

    @SerializedName("status")
    val status: String,             // "PAID", "DECLINED", "OUT_OF_STOCK"

    @SerializedName("message")
    val message: String? = null
)