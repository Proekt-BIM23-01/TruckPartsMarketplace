package com.example.feature_cart.data

import com.example.feature_cart.BuildConfig
import com.example.feature_cart.data.dto.CartItemDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepository @Inject constructor(
    private val api: CartApi
) {
    private val key = BuildConfig.SUPABASE_ANON_KEY

    suspend fun getCart(): List<CartItemDto> = api.getCart(apiKey = key)

    suspend fun updateQuantity(cartItemId: Long, newQuantity: Int) =
        api.updateQuantity(
            apiKey = key,
            id = "eq.$cartItemId",
            body = mapOf("quantity" to newQuantity)
        )

    suspend fun removeItem(cartItemId: Long) =
        api.removeItem(apiKey = key, id = "eq.$cartItemId")

    suspend fun clearCart() = api.clearCart(apiKey = key)
}