package com.example.feature.checkout.data.supabase

import com.example.feature.checkout.data.supabase.dto.OrderInsertDto
import com.example.feature.checkout.data.supabase.dto.OrderItemInsertDto
import com.example.feature.checkout.data.supabase.dto.OrderResponseDto
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface SupabaseApi {

    @POST("rest/v1/orders")
    suspend fun insertOrder(
        @Header("apikey") apiKey: String, // Только apikey, без Authorization
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: OrderInsertDto
    ): List<OrderResponseDto>

    @POST("rest/v1/order_items")
    suspend fun insertOrderItems(
        @Header("apikey") apiKey: String,
        @Header("Prefer") prefer: String = "return=minimal",
        @Body body: List<OrderItemInsertDto>
    ): Unit
}