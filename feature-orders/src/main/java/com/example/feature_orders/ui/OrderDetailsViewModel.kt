package com.example.feature_orders.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.feature_orders.BuildConfig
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

    private val _items = MutableStateFlow<List<OrderItemDto>>(emptyList())
    val items: StateFlow<List<OrderItemDto>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadItems()
    }

    private fun loadItems() {
        viewModelScope.launch {
            _isLoading.update { true }
            try {
                val response = api.getOrderItems(
                    apiKey = BuildConfig.SUPABASE_ANON_KEY,
                    orderId = "eq.$orderId"
                )
                _items.update { response }
            } catch (e: Exception) {
                android.util.Log.e("OrderDetailsError", "Ошибка: ${e.message}")
            } finally {
                _isLoading.update { false }
            }
        }
    }
}