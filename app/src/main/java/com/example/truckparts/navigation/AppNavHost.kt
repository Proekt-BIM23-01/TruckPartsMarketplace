package com.example.truckparts.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.feature.checkout.navigation.navigateToCheckout
import com.example.feature.checkout.navigation.registerCheckoutGraph
import com.example.truckparts.ui.cart.CartScreen
import com.example.truckparts.ui.success.SuccessScreen
import com.example.feature_orders.ui.OrdersScreen

/**
 * Единая навигация приложения. Здесь регистрируются все маршруты:
 * - cart — корзина (заглушка)
 * - checkout — модуль оплаты (регистрируется через публичный API feature-checkout)
 * - success — экран успеха
 */
const val CART_ROUTE = "cart"
const val SUCCESS_ROUTE = "success"

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = CART_ROUTE
    ) {
        // Стартовый экран — корзина
        composable(CART_ROUTE) {
            CartScreen(
                onCheckoutClick = { itemsJson ->
                    navController.navigateToCheckout(itemsJson)
                },
                onOrdersClick = {                          // <-- должна быть эта строка
                    navController.navigate("orders")
                }
            )
        }
        composable("orders") {
            OrdersScreen(
                onOrderClick = { orderId ->
                    android.util.Log.d("Orders", "Клик по заказу $orderId")
                }
            )
        }

        // Регистрируем маршрут оплаты из модуля feature-checkout.
        // app-модуль не знает, что внутри — ViewModel, Repository, экран. Только API.
        registerCheckoutGraph(navController)

        // Экран успеха
        composable(
            route = "$SUCCESS_ROUTE/{orderId}",
            arguments = listOf(
                navArgument("orderId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId").orEmpty()
            SuccessScreen(
                orderId = orderId,
                onBackToCart = {
                    navController.navigate(CART_ROUTE) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}