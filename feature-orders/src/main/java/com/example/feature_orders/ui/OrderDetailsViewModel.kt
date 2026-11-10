package com.example.feature_orders.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.feature_orders.BuildConfig
import com.example.feature_orders.data.OrderDto
import com.example.feature_orders.data.OrderItemDto
import com.example.feature_orders.data.OrdersApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderDetailsViewModel @Inject constructor(
    private val api: OrdersApi,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val orderId: Long = savedStateHandle.get<String>("orderId")?.toLongOrNull() ?: 0L

    private val _order = MutableStateFlow<OrderDto?>(null)
    val order: StateFlow<OrderDto?> = _order.asStateFlow()

    private val _items = MutableStateFlow<List<OrderItemDto>>(emptyList())
    val items: StateFlow<List<OrderItemDto>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadDetails()
    }

    private fun loadDetails() {
        viewModelScope.launch {
            _isLoading.update { true }
            try {
                // 1. Загружаем заказ (статус, код получения)
                val orders = api.getOrderById(
                    apiKey = BuildConfig.SUPABASE_ANON_KEY,
                    id = "eq.$orderId"
                )
                _order.update { orders.firstOrNull() }

                // 2. Загружаем позиции
                val items = api.getOrderItems(
                    apiKey = BuildConfig.SUPABASE_ANON_KEY,
                    orderId = "eq.$orderId"
                )
                _items.update { items }
            } catch (e: Exception) {
                android.util.Log.e("OrderDetailsError", "Ошибка: ${e.message}")
            } finally {
                _isLoading.update { false }
            }
        }
    }
}