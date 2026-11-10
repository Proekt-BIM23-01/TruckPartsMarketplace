package com.example.feature_cart.data.dto

import com.google.gson.annotations.SerializedName

data class CartItemDto(
    @SerializedName("id") val id: Long,
    @SerializedName("buyer_id") val buyerId: Long,
    @SerializedName("product_id") val productId: Long,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("added_at") val addedAt: String?,
    @SerializedName("products") val product: ProductDto?
)

data class ProductDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("sku") val sku: String?,
    @SerializedName("price") val price: String,
    @SerializedName("currency") val currency: String
)