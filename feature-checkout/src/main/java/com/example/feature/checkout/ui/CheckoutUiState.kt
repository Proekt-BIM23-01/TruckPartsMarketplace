package com.example.feature.checkout.ui

import com.example.feature.checkout.domain.CheckoutError
import com.example.feature.checkout.domain.CheckoutItem
import java.math.BigDecimal

/**
 * Полное состояние экрана оплаты в один момент времени.
 *
 * Compose будет перерисовывать экран при каждом изменении этого объекта.
 */
data class CheckoutUiState(
    // Данные для отображения
    val items: List<CheckoutItem> = emptyList(),
    val totalAmount: BigDecimal = BigDecimal.ZERO,

    // Состояние процесса оплаты
    val isProcessing: Boolean = false,

    // Одноразовые события (после обработки зануляются)
    val error: CheckoutError? = null,
    val successOrderId: String? = null
) {
    /**
     * Можно ли нажать кнопку "Оплатить".
     * Нельзя, если список пуст или уже идёт обработка.
     */
    val canPay: Boolean
        get() = items.isNotEmpty() && !isProcessing
}