package com.example.truckparts.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import com.example.truckparts.viewmodel.AppViewModel
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.feature.checkout.navigation.navigateToCheckout
import com.example.feature.checkout.navigation.registerCheckoutGraph
import com.example.feature_orders.ui.OrderDetailsScreen
import com.example.feature_orders.ui.OrdersScreen
import com.example.feature_cart.ui.CartScreen
import com.example.truckparts.ui.success.SuccessScreen

const val CART_ROUTE = "cart"
const val SUCCESS_ROUTE = "success"
const val ORDERS_ROUTE = "orders"
const val ORDER_DETAILS_ROUTE = "order_details"

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val appViewModel: AppViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = CART_ROUTE
    ) {
        // 1. Стартовый экран — корзина
        composable(CART_ROUTE) {
            CartScreen(
                onCheckoutClick = { itemsJson ->
                    navController.navigateToCheckout(itemsJson)
                },
                onOrdersClick = {
                    navController.navigate(ORDERS_ROUTE)
                }
            )
        }

        // 2. Экран «Мои заказы»
        composable(ORDERS_ROUTE) {
            OrdersScreen(
                onOrderClick = { orderId ->
                    navController.navigate("$ORDER_DETAILS_ROUTE/$orderId")
                }
            )
        }

        // 3. Экран деталей заказа
        composable(
            route = "$ORDER_DETAILS_ROUTE/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) {
            OrderDetailsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // 4. Экран успеха (сюда переходим после оплаты)
        composable(
            route = "$SUCCESS_ROUTE/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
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

        composable(
            route = "$SUCCESS_ROUTE/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId").orEmpty()

            // Очищаем корзину, как только попали на экран успеха
            androidx.compose.runtime.LaunchedEffect(Unit) {
                appViewModel.clearCart()
            }

            SuccessScreen(
                orderId = orderId,
                onBackToCart = {
                    navController.navigate(CART_ROUTE) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // 5. Регистрируем маршрут оплаты из модуля feature-checkout
        registerCheckoutGraph(navController)
    }
}