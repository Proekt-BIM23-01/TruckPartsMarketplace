package com.example.feature.checkout.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.feature.checkout.domain.CheckoutItem
import com.example.feature.checkout.domain.CheckoutRepository
import com.example.feature.checkout.domain.CheckoutResult
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val repository: CheckoutRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    init {
        // Читаем список товаров, переданный через навигацию (JSON-строка)
        val itemsJson: String? = savedStateHandle[ARG_ITEMS_JSON]
        val items = decodeItems(itemsJson)

        _uiState.update {
            it.copy(
                items = items,
                totalAmount = items.fold(BigDecimal.ZERO) { acc, item -> acc + item.totalPrice }
            )
        }
    }

    /**
     * Обработка нажатия "Оплатить".
     */
    fun onPayClicked() {
        // Защита от двойного тапа
        if (_uiState.value.isProcessing) return

        viewModelScope.launch {
            // 1. Включаем спиннер, чистим прошлые ошибки
            _uiState.update { it.copy(isProcessing = true, error = null) }

            // 2. Дёргаем репозиторий
            val result = repository.submitOrder(_uiState.value.items)

            // 3. Обрабатываем результат
            when (result) {
                is CheckoutResult.Success -> {
                    _uiState.update {
                        it.copy(isProcessing = false, successOrderId = result.orderId)
                    }
                }
                is CheckoutResult.Failure -> {
                    _uiState.update {
                        it.copy(isProcessing = false, error = result.reason)
                    }
                }
            }
        }
    }

    /**
     * ViewModel уведомляет UI, что ошибка показана — зануляем, чтобы не было повторов.
     */
    fun onErrorShown() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * Декодирует JSON-строку из SavedStateHandle в список товаров.
     * Если строка пустая или битая — возвращаем пустой список.
     */
    private fun decodeItems(json: String?): List<CheckoutItem> {
        if (json.isNullOrBlank()) return emptyList()

        return runCatching {
            val type = object : TypeToken<List<CheckoutItem>>() {}.type
            Gson().fromJson<List<CheckoutItem>>(json, type)
        }.getOrDefault(emptyList())
    }

    companion object {
        /**
         * Ключ, под которым список товаров кладётся в аргументы навигации.
         * Используется и в графе навигации, и здесь.
         */
        const val ARG_ITEMS_JSON = "items_json"
    }
}