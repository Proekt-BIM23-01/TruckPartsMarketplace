package com.example.feature.checkout.data

import com.example.feature.checkout.BuildConfig
import com.example.feature.checkout.data.supabase.SupabaseApi
import com.example.feature.checkout.data.supabase.dto.OrderInsertDto
import com.example.feature.checkout.data.supabase.dto.OrderItemInsertDto
import com.example.feature.checkout.domain.*
import kotlinx.coroutines.delay
import java.math.BigDecimal
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseCheckoutRepository @Inject constructor(
    private val api: SupabaseApi
) : CheckoutRepository {

    private val apiKey: String = BuildConfig.SUPABASE_ANON_KEY
    private val bearer: String = "Bearer $apiKey"

    override suspend fun submitOrder(items: List<CheckoutItem>): CheckoutResult {
        return submitOrderWithToken(items, paymentToken = "fake")
    }

    override suspend fun submitOrderWithToken(
        items: List<CheckoutItem>,
        paymentToken: String
    ): CheckoutResult {
        return try {
            // 1. Считаем итог
            val totalAmount = items.fold(BigDecimal.ZERO) { acc, item ->
                acc + item.totalPrice
            }.toPlainString()

            // 2. Вставляем заказ

            val deliveryCode = (1000..9999).random().toString()
            val orderDto = OrderInsertDto(
                buyerId = 1L,
                status = "paid",
                totalAmount = totalAmount,
                deliveryCode = deliveryCode // <-- передали
            )

            val createdOrders = api.insertOrder(
                apiKey = apiKey,
                body = orderDto
            )

            val orderId = createdOrders.firstOrNull()?.id
                ?: return CheckoutResult.Failure(
                    CheckoutError.Unknown("Supabase вернул пустой ответ при создании заказа")
                )

            // 3. Вставляем позиции (нужен seller_id — берём из товара)
            // Пока заполняем seller_id = 1L, потому что в CheckoutItem его нет.
            // В будущем нужно брать из каталога.
            val itemsDto = items.map { item ->
                OrderItemInsertDto(
                    orderId = orderId,
                    productId = item.productId,
                    sellerId = 1L,   // TODO: реальный seller_id
                    quantity = item.quantity,
                    unitPrice = item.price.toPlainString()
                )
            }

            api.insertOrderItems(
                apiKey = apiKey,
                body = itemsDto
            )

            CheckoutResult.Success(orderId = "ORD-$orderId")

        } catch (e: Exception) {
            val errorMsg = buildString {
                append("ОШИБКА: ${e.message}\n")
                if (e is retrofit2.HttpException) {
                    append("КОД: ${e.code()}\n")
                    append("ТЕЛО ОТВЕТА: ${e.response()?.errorBody()?.string()}\n")
                }
                append("СТЕК: ${e.stackTraceToString()}")
            }

            // 1. Логируем в Logcat (на всякий случай)
            android.util.Log.e("SupabaseError", errorMsg)

            // 2. Сохраняем в файл на телефоне
            try {
                val file = java.io.File(
                    android.os.Environment.getExternalStoragePublicDirectory(
                        android.os.Environment.DIRECTORY_DOWNLOADS
                    ), "supabase_error.txt"
                )
                file.writeText(errorMsg)
                android.util.Log.e("SupabaseError", "Файл с ошибкой сохранён: ${file.absolutePath}")
            } catch (fileEx: Exception) {
                android.util.Log.e("SupabaseError", "Не удалось сохранить файл: ${fileEx.message}")
            }

            CheckoutResult.Failure(CheckoutError.Unknown(errorMsg))
        }
    }
}