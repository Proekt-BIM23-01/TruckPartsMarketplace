package com.example.feature.checkout.ui

import com.example.feature.checkout.domain.CheckoutError

/**
 * Преобразует доменную ошибку в человекочитаемое сообщение для Snackbar.
 */
fun CheckoutError.toUserMessage(): String = when (this) {
    CheckoutError.NetworkError -> "Нет соединения. Проверьте интернет и попробуйте снова."
    CheckoutError.PaymentDeclined -> "Платёж отклонён. Попробуйте другой способ оплаты."
    CheckoutError.OutOfStock -> "Товар уже продан. Обновите корзину."
    is CheckoutError.Unknown -> "Ошибка: $message"
}