package com.example.feature.checkout.domain

/**
 * Результат операции оплаты.
 * Sealed interface — компилятор заставит обработать все случаи через when.
 */
sealed interface CheckoutResult {
    data class Success(val orderId: String) : CheckoutResult
    data class Failure(val reason: CheckoutError) : CheckoutResult
}

/**
 * Возможные причины неудачи оплаты.
 */
sealed interface CheckoutError {
    data object NetworkError : CheckoutError
    data object PaymentDeclined : CheckoutError
    data object OutOfStock : CheckoutError
    data class Unknown(val message: String) : CheckoutError
}