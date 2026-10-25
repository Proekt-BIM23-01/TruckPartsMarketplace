package com.example.truckparts.ui.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.gson.Gson
import java.math.BigDecimal

/**
 * Временная заглушка корзины. Мы не делаем её по-настоящему —
 * просто показываем тестовые товары и кнопку "Перейти к оплате".
 *
 * Когда ваши коллеги сделают настоящую корзину — этот экран просто удалится,
 * а навигация на checkout останется.
 */
@Composable
fun CartScreen(
    onCheckoutClick: (itemsJson: String) -> Unit,
    onOrdersClick: () -> Unit
) {
    // Тестовый список товаров. Должен совпадать с моделью CheckoutItem.
    // Собираем руками, чтобы не зависеть от модуля оплаты на этом этапе.
    val testItemsJson = rememberTestItemsJson()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Корзина",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        TestItemCard(
            article = "FLT-001-ABC",
            name = "Фильтр масляный MANN W 950/4",
            price = "1500.00",
            quantity = 2
        )
        TestItemCard(
            article = "BRK-777-XYZ",
            name = "Колодки тормозные передние",
            price = "4200.00",
            quantity = 1
        )
        TestItemCard(
            article = "OIL-5W40-20L",
            name = "Масло моторное 5W-40, 20 л",
            price = "8900.00",
            quantity = 1
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onOrdersClick,   // <-- именно onOrdersClick
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Мои заказы")
        }

        Button(
            onClick = { onCheckoutClick(testItemsJson) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "Перейти к оплате",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun TestItemCard(
    article: String,
    name: String,
    price: String,
    quantity: Int
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Артикул: $article",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "$price ₽ × $quantity шт.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * Формирует JSON со списком тестовых товаров в формате CheckoutItem.
 * BigDecimal сериализуется как строка автоматически.
 */
private fun rememberTestItemsJson(): String {
    val items = listOf(
        mapOf(
            "productId" to 1L,
            "article" to "FLT-001-ABC",
            "name" to "Фильтр масляный MANN W 950/4",
            "price" to "1500.00",
            "quantity" to 2
        ),
        mapOf(
            "productId" to 2L,
            "article" to "BRK-777-XYZ",
            "name" to "Колодки тормозные передние",
            "price" to "4200.00",
            "quantity" to 1
        ),
        mapOf(
            "productId" to 3L,
            "article" to "OIL-5W40-20L",
            "name" to "Масло моторное 5W-40, 20 л",
            "price" to "8900.00",
            "quantity" to 1
        )
    )

    // Gson сериализует Map<String, Any> в JSON-объект.
    // ViewModel обратно распарсит это в List<CheckoutItem>.
    return Gson().toJson(items)
}