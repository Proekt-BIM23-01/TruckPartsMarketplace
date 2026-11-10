package com.example.feature_cart.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.feature_cart.data.CartRepository
import com.example.feature_cart.data.dto.CartItemDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartUiState(
    val items: List<CartItemDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CartViewModel @Inject constructor(
    private val repository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    init {
        loadCart()
    }

    fun loadCart() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val items = repository.getCart()
                _uiState.update { it.copy(isLoading = false, items = items) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Ошибка") }
            }
        }
    }

    fun increaseQuantity(item: CartItemDto) = changeQuantity(item, item.quantity + 1)

    fun decreaseQuantity(item: CartItemDto) {
        if (item.quantity <= 1) return
        changeQuantity(item, item.quantity - 1)
    }

    private fun changeQuantity(item: CartItemDto, newQuantity: Int) {
        viewModelScope.launch {
            try {
                repository.updateQuantity(item.id, newQuantity)
                loadCart()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun removeItem(item: CartItemDto) {
        viewModelScope.launch {
            try {
                repository.removeItem(item.id)
                loadCart()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}