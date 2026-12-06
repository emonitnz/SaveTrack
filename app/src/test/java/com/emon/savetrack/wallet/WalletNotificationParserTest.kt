package com.emon.savetrack.wallet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WalletNotificationParserTest {

    @Test
    fun amountAndShopInOneLine() {
        val result = WalletNotificationParser.parse("Google Wallet", "$12.50 at Countdown")
        assertEquals(WalletPayment(12.50, "Countdown"), result)
    }

    @Test
    fun shopInTitleAmountInText() {
        val result = WalletNotificationParser.parse("Countdown", "$12.50 with Visa •••• 1234")
        assertEquals(WalletPayment(12.50, "Countdown"), result)
    }

    @Test
    fun amountWithThousandsSeparator() {
        val result = WalletNotificationParser.parse("Noel Leeming", "NZ$1,249.00")
        assertEquals(WalletPayment(1249.00, "Noel Leeming"), result)
    }

    @Test
    fun amountWithoutSeparator() {
        val result = WalletNotificationParser.parse("JB Hi-Fi", "$1249.00")
        assertEquals(WalletPayment(1249.00, "JB Hi-Fi"), result)
    }

    @Test
    fun noShopNameUsesFallback() {
        val result = WalletNotificationParser.parse("Google Wallet", "$8.20")
        assertEquals(WalletPayment(8.20, "Google Wallet payment"), result)
    }

    @Test
    fun declinedPaymentIsIgnored() {
        assertNull(WalletNotificationParser.parse("Payment declined", "$20.00 at Mitre 10"))
    }

    @Test
    fun cardAddedMessageIsIgnored() {
        assertNull(WalletNotificationParser.parse("Card added to Google Wallet", "Your Visa is ready to use"))
    }

    @Test
    fun noAmountIsIgnored() {
        assertNull(WalletNotificationParser.parse("Google Wallet", "Tap to pay is set up"))
    }
}
