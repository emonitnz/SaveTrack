package com.emon.savetrack.wallet

/**
 * A payment found in a Google Wallet notification.
 */
data class WalletPayment(val amount: Double, val merchant: String)

/**
 * Turns the text of a Google Wallet notification into a payment.
 *
 * Google Wallet's wording can differ by phone, card and app version, so this is
 * deliberately flexible. It looks for a dollar amount, then tries to find the shop name:
 *   "$12.50 at Countdown"                    -> 12.50, Countdown
 *   title "Countdown", text "$12.50 with Visa" -> 12.50, Countdown
 * Anything that isn't a completed payment (declined, refund, card added...) is ignored.
 *
 * Kept free of Android classes so it can be unit-tested on the computer.
 */
object WalletNotificationParser {

    private const val FALLBACK_MERCHANT = "Google Wallet payment"

    // $12.50, NZ$12.50, $1,234.56, $ 7
    private val amountRegex =
        Regex("""(?:NZ)?\$\s?([0-9]{1,3}(?:,[0-9]{3})+(?:\.[0-9]{1,2})?|[0-9]+(?:\.[0-9]{1,2})?)""")

    // "... at Countdown" (stops at " with ", " on ", a full stop or a new line)
    private val atMerchantRegex =
        Regex("""\bat\s+(.+?)(?:\s+with\s+|\s+on\s+|\s+using\s+|[.\n]|$)""", RegexOption.IGNORE_CASE)

    private val ignoreWords = listOf(
        "declined", "failed", "refund", "refunded", "added to", "verify",
        "verification", "set up", "ready to use", "removed", "expired", "pending"
    )

    fun parse(title: String?, text: String?): WalletPayment? {
        val cleanTitle = title?.trim().orEmpty()
        val cleanText = text?.trim().orEmpty()
        val combined = "$cleanTitle\n$cleanText"

        if (ignoreWords.any { combined.contains(it, ignoreCase = true) }) return null

        val amountMatch = amountRegex.find(combined) ?: return null
        val amount = amountMatch.groupValues[1].replace(",", "").toDoubleOrNull() ?: return null
        if (amount <= 0.0) return null

        return WalletPayment(amount, findMerchant(cleanTitle, cleanText))
    }

    private fun findMerchant(title: String, text: String): String {
        // 1. "$12.50 at Countdown"
        for (part in listOf(title, text)) {
            atMerchantRegex.find(part)?.groupValues?.get(1)?.trim()?.let { name ->
                if (name.isNotEmpty() && !amountRegex.containsMatchIn(name)) return name
            }
        }
        // 2. The shop is the line that has no amount in it (usually the title)
        if (title.isNotEmpty() && !amountRegex.containsMatchIn(title) &&
            !title.contains("wallet", ignoreCase = true)
        ) return title
        if (text.isNotEmpty() && !amountRegex.containsMatchIn(text)) return text

        return FALLBACK_MERCHANT
    }
}
