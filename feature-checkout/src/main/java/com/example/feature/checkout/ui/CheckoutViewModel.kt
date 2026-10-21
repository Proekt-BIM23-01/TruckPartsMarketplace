package com.example.feature.checkout.ui

import android.app.Activity
import android.content.Intent
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.feature.checkout.BuildConfig
import com.example.feature.checkout.domain.CheckoutError
import com.example.feature.checkout.domain.CheckoutItem
import com.example.feature.checkout.domain.CheckoutRepository
import com.example.feature.checkout.domain.CheckoutResult
import com.example.feature.checkout.payment.YooKassaPaymentManager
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

    // Менеджер для работы с SDK ЮKassa
    private val yooKassaPaymentManager = YooKassaPaymentManager()

    init {
        // Читаем JSON со списком товаров из аргументов навигации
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
     * Создаёт Intent для открытия формы оплаты ЮKassa.
     * Вызывается из CheckoutScreen при нажатии кнопки "Оплатить".
     */
    fun createPaymentIntent(activity: Activity): Intent {
        return yooKassaPaymentManager.createTokenizeIntent(
            activity = activity,
            clientApplicationKey = BuildConfig.YOOKASSA_CLIENT_KEY,
            shopId = BuildConfig.YOOKASSA_SHOP_ID,
            totalAmount = _uiState.value.totalAmount
        )
    }

    /**
     * Обрабатывает результат работы SDK ЮKassa.
     * Вызывается из CheckoutScreen, когда форма оплаты закрылась.
     *
     * @param resultJson JSON-строка с результатом от SDK, либо null, если пользователь отменил.
     */
    fun onPaymentResult(resultJson: String?) {
        // Пользователь закрыл форму или отменил оплату
        if (resultJson == null) {
            _uiState.update { it.copy(isProcessing = false) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, error = null) }

            // Извлекаем платёжный токен из JSON
            val token = parsePaymentToken(resultJson)
            if (token == null) {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        error = CheckoutError.Unknown("Не удалось получить токен оплаты")
                    )
                }
                return@launch
            }

            // Отправляем заказ с токеном в репозиторий
            val checkoutResult = repository.submitOrderWithToken(
                items = _uiState.value.items,
                paymentToken = token
            )

            when (checkoutResult) {
                is CheckoutResult.Success -> {
                    _uiState.update {
                        it.copy(isProcessing = false, successOrderId = checkoutResult.orderId)
                    }
                }
                is CheckoutResult.Failure -> {
                    _uiState.update {
                        it.copy(isProcessing = false, error = checkoutResult.reason)
                    }
                }
            }
        }
    }

    /**
     * Зануляем ошибку после показа Snackbar, чтобы она не показывалась повторно.
     */
    fun onErrorShown() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * Парсит JSON от SDK ЮKassa и достаёт поле paymentToken.
     */
    private fun parsePaymentToken(json: String): String? {
        return runCatching {
            val map = Gson().fromJson(json, Map::class.java)
            map["paymentToken"] as? String
        }.getOrNull()
    }

    /**
     * Декодирует JSON-строку со списком товаров в List<CheckoutItem>.
     */
    private fun decodeItems(json: String?): List<CheckoutItem> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val type = object : TypeToken<List<CheckoutItem>>() {}.type
            Gson().fromJson<List<CheckoutItem>>(json, type)
        }.getOrDefault(emptyList())
    }

    companion object {
        const val ARG_ITEMS_JSON = "items_json"
    }
}