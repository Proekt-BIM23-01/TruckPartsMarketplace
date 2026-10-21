package com.example.feature.checkout.data

import com.example.feature.checkout.domain.CheckoutError
import com.example.feature.checkout.domain.CheckoutItem
import com.example.feature.checkout.domain.CheckoutRepository
import com.example.feature.checkout.domain.CheckoutResult
import kotlinx.coroutines.delay
import java.util.UUID
import javax.inject.Inject
import kotlin.random.Random

/**
 * Фейковая реализация репозитория. Эмулирует поведение сервера:
 *  - задержку сети
 *  - проверку "товар уже продан"
 *  - случайные отказы оплаты и сетевые ошибки
 *  - "удаление" проданных товаров из воображаемой БД
 *
 * Когда появится реальный бэкенд — заменим этот класс на CheckoutRepositoryImpl,
 * который будет ходить через Retrofit. Всё остальное (ViewModel, UI) останется без изменений.
 */
class FakeCheckoutRepository @Inject constructor() : CheckoutRepository {

    /**
     * Имитация таблицы "проданные товары" в БД.
     * Внутри — множество ID товаров, которые уже кто-то купил.
     * Когда реальный бэкенд появится, это будет UPDATE/DELETE в SQL.
     */
    private val soldProductIds: MutableSet<Long> = mutableSetOf()

    override suspend fun submitOrder(items: List<CheckoutItem>): CheckoutResult {
        // 1. Эмулируем сетевую задержку (1.5 секунды)
        delay(1500)

        // 2. Проверяем, не продан ли уже какой-нибудь из товаров
        val alreadySold = items.firstOrNull { it.productId in soldProductIds }
        if (alreadySold != null) {
            return CheckoutResult.Failure(CheckoutError.OutOfStock)
        }

        // 3. С вероятностью 10% — "оплата отклонена" (для тестирования UI ошибок)
        if (Random.nextInt(100) < 10) {
            return CheckoutResult.Failure(CheckoutError.PaymentDeclined)
        }

        // 4. С вероятностью 5% — "сеть упала"
        if (Random.nextInt(100) < 5) {
            return CheckoutResult.Failure(CheckoutError.NetworkError)
        }

        // 5. Успех: помечаем товары проданными и возвращаем номер заказа
        soldProductIds.addAll(items.map { it.productId })
        val orderId = "ORD-${UUID.randomUUID().toString().take(8).uppercase()}"

        return CheckoutResult.Success(orderId)
    }
    override suspend fun submitOrderWithToken(
        items: List<CheckoutItem>,
        paymentToken: String
    ): CheckoutResult {
        delay(1500)

        android.util.Log.d("Checkout", "Got payment token: ${paymentToken.take(12)}...")

        val alreadySold = items.firstOrNull { it.productId in soldProductIds }
        if (alreadySold != null) {
            return CheckoutResult.Failure(CheckoutError.OutOfStock)
        }

        soldProductIds.addAll(items.map { it.productId })
        val orderId = "ORD-${java.util.UUID.randomUUID().toString().take(8).uppercase()}"
        return CheckoutResult.Success(orderId)
    }
}