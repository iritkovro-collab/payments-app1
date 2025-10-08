package com.example.paymentsapp.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.paymentsapp.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PaymentReminderWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val id = inputData.getLong("paymentId", -1L)
        if (id == -1L) return@withContext Result.failure()
        val db = AppDatabase.getInstance(applicationContext)
        val payment = db.paymentDao().getPayment(id) ?: return@withContext Result.failure()
        showNotification(payment.title, "Сумма: ${payment.amountCents / 100.0}")
        Result.success()
    }
    private fun showNotification(title: String, text: String) {
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "payments_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(channelId, "Платежи", NotificationManager.IMPORTANCE_HIGH)
            nm.createNotificationChannel(ch)
        }
        val notif = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .build()
        nm.notify((System.currentTimeMillis()%Int.MAX_VALUE).toInt(), notif)
    }
}
