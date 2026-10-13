package com.example.feature.checkout.navigation

import android.net.Uri
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.feature.checkout.ui.CheckoutScreen
import com.example.feature.checkout.ui.CheckoutViewModel

const val CHECKOUT_ROUTE = "checkout"
const val ARG_ITEMS_JSON = CheckoutViewModel.ARG_ITEMS_JSON

fun NavGraphBuilder.registerCheckoutGraph(
    navController: NavController
) {
    composable(
        route = "$CHECKOUT_ROUTE/{$ARG_ITEMS_JSON}",
        arguments = listOf(
            navArgument(ARG_ITEMS_JSON) {
                type = NavType.StringType
            }
        )
    ) {
        CheckoutScreen(
            onBackClick = { navController.popBackStack() },
            onSuccess = { orderId ->
                navController.navigate("success/$orderId") {
                    popUpTo(CHECKOUT_ROUTE) { inclusive = true }
                }
            }
        )
    }
}

/**
 * Навигация на экран оплаты.
 * ВАЖНО: JSON кодируется через Uri.encode(), иначе NavController
 * падает на символах { } " : , [ ]
 */
fun NavController.navigateToCheckout(itemsJson: String) {
    val encoded = Uri.encode(itemsJson)
    navigate("$CHECKOUT_ROUTE/$encoded")
}