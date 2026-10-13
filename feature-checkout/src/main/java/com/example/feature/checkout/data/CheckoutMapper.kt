package com.example.feature.checkout.data

import com.example.feature.checkout.data.dto.CheckoutItemDto
import com.example.feature.checkout.data.dto.CheckoutRequest
import com.example.feature.checkout.data.dto.CheckoutResponse
import com.example.feature.checkout.domain.CheckoutError
import com.example.feature.checkout.domain.CheckoutItem
import com.example.feature.checkout.domain.CheckoutResult
import java.math.BigDecimal

/**
 * Конвертирует список domain-моделей в тело HTTP-запроса.
 */
fun List<CheckoutItem>.toRequest(): CheckoutRequest = CheckoutRequest(
    items = map { it.toDto() },
    totalAmount = fold(BigDecimal.ZERO) { acc, item -> acc + item.totalPrice }.toPlainString(),
    clientTimestamp = System.currentTimeMillis()
)

/**
 * Конвертирует одну domain-модель в DTO.
 */
fun CheckoutItem.toDto(): CheckoutItemDto = CheckoutItemDto(
    productId = productId,
    article = article,
    quantity = quantity,
    price = price.toPlainString()
)

/**
 * Конвертирует ответ сервера в domain-результат.
 * Именно это будет использовать реальная реализация репозитория.
 */
fun CheckoutResponse.toDomain(): CheckoutResult = when (status) {
    "PAID" -> CheckoutResult.Success(orderId)
    "DECLINED" -> CheckoutResult.Failure(CheckoutError.PaymentDeclined)
    "OUT_OF_STOCK" -> CheckoutResult.Failure(CheckoutError.OutOfStock)
    else -> CheckoutResult.Failure(CheckoutError.Unknown(message ?: "Unknown status"))
}