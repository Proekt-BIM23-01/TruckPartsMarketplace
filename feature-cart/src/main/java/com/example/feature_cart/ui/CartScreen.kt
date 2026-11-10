package com.example.feature_cart.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.feature_cart.data.dto.CartItemDto
import com.google.gson.Gson
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    onCheckoutClick: (itemsJson: String) -> Unit,
    onOrdersClick: () -> Unit,
    viewModel: CartViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Корзина") }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // 1. Основное содержимое (список или заглушка)
            if (state.isLoading) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (state.items.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("Корзина пуста")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.items, key = { it.id }) { item ->
                        CartItemRow(
                            item = item,
                            onPlus = { viewModel.increaseQuantity(item) },
                            onMinus = { viewModel.decreaseQuantity(item) },
                            onRemove = { viewModel.removeItem(item) }
                        )
                    }
                }

                // Итоговая сумма
                val total = state.items.fold(BigDecimal.ZERO) { acc, item ->
                    val price = item.product?.price?.toBigDecimalOrNull() ?: BigDecimal.ZERO
                    acc + price.multiply(BigDecimal(item.quantity))
                }

                Text(
                    text = "Итого: $total ₽",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(16.dp)
                )

                // Кнопка "Перейти к оплате" — только если есть товары
                Button(
                    onClick = {
                        val itemsJson = Gson().toJson(state.items.map { it.toCheckoutJson() })
                        onCheckoutClick(itemsJson)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    Text("Перейти к оплате")
                }
            }

            // 2. Кнопка "Мои заказы" — ВСЕГДА внизу
            OutlinedButton(
                onClick = onOrdersClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("Мои заказы")
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItemDto,
    onPlus: () -> Unit,
    onMinus: () -> Unit,
    onRemove: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Артикул: ${item.product?.sku ?: "—"}", style = MaterialTheme.typography.labelMedium)
            Text(item.product?.name ?: "Товар #${item.productId}", style = MaterialTheme.typography.titleMedium)
            Text("Цена: ${item.product?.price ?: "0"} ${item.product?.currency ?: "RUB"}")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onMinus) { Icon(Icons.Filled.Remove, "Уменьшить") }
                Text("${item.quantity} шт.", style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onPlus) { Icon(Icons.Filled.Add, "Увеличить") }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onRemove) { Icon(Icons.Filled.Delete, "Удалить") }
            }
        }
    }
}

private fun CartItemDto.toCheckoutJson(): Map<String, Any> = mapOf(
    "productId" to productId,
    "article" to (product?.sku ?: ""),
    "name" to (product?.name ?: ""),
    "price" to (product?.price ?: "0"),
    "quantity" to quantity
)