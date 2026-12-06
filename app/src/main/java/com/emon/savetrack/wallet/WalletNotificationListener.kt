package com.emon.savetrack.wallet

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.emon.savetrack.SaveTrackApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Listens for Google Wallet payment notifications and saves each payment
 * as an expense marked "needs a reason".
 *
 * Android only connects this service after the user turns on notification
 * access for SaveTrack in Settings. It reads Google Wallet notifications only.
 */
class WalletNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != GOOGLE_WALLET_PACKAGE) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()

        // Logged so the parser can be adjusted to the exact wording on this phone
        Log.d(TAG, "Wallet notification -> title: \"$title\" | text: \"$text\"")

        val payment = WalletNotificationParser.parse(title, text)
        if (payment == null) {
            Log.d(TAG, "Not a payment, ignored")
            return
        }

        val repository = (application as SaveTrackApplication).repository
        scope.launch {
            val saved = repository.addAutoExpense(payment.amount, payment.merchant, sbn.postTime)
            Log.d(TAG, if (saved) "Saved: $payment" else "Duplicate skipped: $payment")
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val GOOGLE_WALLET_PACKAGE = "com.google.android.apps.walletnfcrel"
        private const val TAG = "SaveTrackWallet"
    }
}
