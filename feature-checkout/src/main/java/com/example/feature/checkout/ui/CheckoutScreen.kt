package com.example.feature.checkout.ui

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.feature.checkout.ui.components.CheckoutItemRow
import com.example.feature.checkout.ui.components.TotalSection
import com.google.gson.Gson
import ru.yoomoney.sdk.kassa.payments.Checkout

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    onBackClick: () -> Unit,
    onSuccess: (orderId: String) -> Unit,
    viewModel: CheckoutViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    //import ru.yoomoney.sdk.kassa.payments.Checkout // Добавь этот импорт, если его нет

    val paymentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // Используем официальный метод извлечения результата
            val tokenizationResult = result.data?.let { Checkout.createTokenizationResult(it) }
            val token = tokenizationResult?.paymentToken

            // Отправляем токен в ViewModel (обернем в простую JSON-строку, чтобы не менять логику парсинга)
            val json = Gson().toJson(mapOf("paymentToken" to token))
            viewModel.onPaymentResult(json)
        } else {
            // Пользователь отменил оплату (RESULT_CANCELED) или произошла ошибка
            viewModel.onPaymentResult(null)
        }
    }

    LaunchedEffect(state.error) {
        val error = state.error ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message = error.toUserMessage(), actionLabel = "OK")
        viewModel.onErrorShown()
    }

    LaunchedEffect(state.successOrderId) {
        val orderId = state.successOrderId ?: return@LaunchedEffect
        onSuccess(orderId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Оформление заказа") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            TotalSection(
                total = state.totalAmount,
                isProcessing = state.isProcessing,
                enabled = state.canPay,
                onPayClick = {
                    val intent = viewModel.createPaymentIntent(context as Activity)
                    paymentLauncher.launch(intent)
                }
            )
        }
    ) { paddingValues ->
        if (state.items.isEmpty()) {
            EmptyState(Modifier.padding(paddingValues))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.items, key = { it.productId }) { item ->
                    CheckoutItemRow(item)
                }
            }
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = "Нет товаров для оплаты",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}