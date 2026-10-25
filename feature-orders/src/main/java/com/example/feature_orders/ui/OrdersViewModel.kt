package com.example.feature_orders.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.feature_orders.BuildConfig
import com.example.feature_orders.data.OrderDto
import com.example.feature_orders.data.OrdersApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val api: OrdersApi
) : ViewModel() {

    private val _orders = MutableStateFlow<List<OrderDto>>(emptyList())
    val orders: StateFlow<List<OrderDto>> = _orders.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadOrders()
    }

    fun loadOrders() {
        viewModelScope.launch {
            _isLoading.update { true }
            try {
                val response = api.getOrders(apiKey = BuildConfig.SUPABASE_ANON_KEY)
                _orders.update { response }
            } catch (e: Exception) {
                android.util.Log.e("OrdersError", "Ошибка загрузки: ${e.message}")
            } finally {
                _isLoading.update { false }
            }
        }
    }
}