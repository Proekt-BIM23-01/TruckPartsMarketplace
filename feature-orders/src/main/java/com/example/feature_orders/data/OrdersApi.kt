package com.example.feature_orders.data

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface OrdersApi {

    @GET("rest/v1/orders")
    suspend fun getOrders(
        @Header("apikey") apiKey: String,
        @Query("buyer_id") buyerId: String = "eq.1",
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): List<OrderDto>

    @GET("rest/v1/order_items")
    suspend fun getOrderItems(
        @Header("apikey") apiKey: String,
        @Query("order_id") orderId: String,   // например, "eq.5"
        @Query("select") select: String = "*"
    ): List<OrderItemDto>

    @GET("rest/v1/orders")
    suspend fun getOrderById(
        @Header("apikey") apiKey: String,
        @Query("id") id: String
    ): List<OrderDto>
}