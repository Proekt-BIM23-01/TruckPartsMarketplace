package com.example.feature.checkout.payment

import android.app.Activity
import android.content.Intent
import ru.yoomoney.sdk.kassa.payments.Checkout
import ru.yoomoney.sdk.kassa.payments.checkoutParameters.Amount
import ru.yoomoney.sdk.kassa.payments.checkoutParameters.PaymentMethodType
import ru.yoomoney.sdk.kassa.payments.checkoutParameters.PaymentParameters
import ru.yoomoney.sdk.kassa.payments.checkoutParameters.SavePaymentMethod
import java.math.BigDecimal
import java.util.Currency
import ru.yoomoney.sdk.kassa.payments.checkoutParameters.TestParameters

/**
 * Обёртка над YooKassa Android SDK.
 * Отвечает за формирование Intent для запуска формы оплаты.
 */
class YooKassaPaymentManager {

    /**
     * Создаёт Intent, который открывает нативную форму оплаты ЮKassa.
     */
    fun createTokenizeIntent(
        activity: Activity,
        clientApplicationKey: String,
        shopId: String,
        totalAmount: BigDecimal,
        title: String = "TruckParts",
        subtitle: String = "Оплата заказа"
    ): Intent {
        val paymentParameters = PaymentParameters(
            amount = Amount(totalAmount, Currency.getInstance("RUB")),
            title = title,
            subtitle = subtitle,
            clientApplicationKey = clientApplicationKey,
            shopId = shopId,
            savePaymentMethod = SavePaymentMethod.OFF,
            paymentMethodTypes = setOf(PaymentMethodType.BANK_CARD)

        )
        val testParameters = TestParameters(
            showLogs = true
        )

        return Checkout.createTokenizeIntent(activity, paymentParameters,testParameters)
    }
}