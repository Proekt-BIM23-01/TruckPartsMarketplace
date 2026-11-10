package com.example.feature_cart.data

import com.example.feature_cart.data.dto.CartItemDto
import retrofit2.http.*

interface CartApi {
    @GET("rest/v1/cart_items")
    suspend fun getCart(
        @Header("apikey") apiKey: String,
        @Query("buyer_id") buyerId: String = "eq.1",
        @Query("select") select: String = "*,products(*)"
    ): List<CartItemDto>

    @PATCH("rest/v1/cart_items")
    suspend fun updateQuantity(
        @Header("apikey") apiKey: String,
        @Query("id") id: String,
        @Body body: Map<String, Int>
    )

    @DELETE("rest/v1/cart_items")
    suspend fun removeItem(
        @Header("apikey") apiKey: String,
        @Query("id") id: String
    )

    @DELETE("rest/v1/cart_items")
    suspend fun clearCart(
        @Header("apikey") apiKey: String,
        @Query("buyer_id") buyerId: String = "eq.1"
    )
}