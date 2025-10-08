
package com.example.paymentsapp.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.paymentsapp.data.Repository
import com.example.paymentsapp.data.Payment
import com.example.paymentsapp.data.Card
import com.example.paymentsapp.util.CsvUtil
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import kotlin.math.max

sealed class ScreenState { object List: ScreenState() ; object Create: ScreenState(); data class Detail(val paymentId: Long): ScreenState()
    object Cards: ScreenState(); object CreateCard: ScreenState() }

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository.create(app)
    val payments = repo.payments().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val cards = repo.cards().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        viewModelScope.launch {
            // ensure at least one demo card exists
            val current = cards.value
            if (current.isEmpty()) {
                repo.insertCard(Card(displayName = "Demo Visa ****4242", bank = "Demo Bank", last4 = "4242"))
            }
        }
    }

    // Simple UI state
    var screenState: ScreenState = ScreenState.List
        private set

    fun navigateTo(s: ScreenState) { screenState = s }

    fun addSampleData() { viewModelScope.launch {
        val cId = repo.insertCard(Card(displayName = "Visa **** 4242", bank = "Demo Bank", last4 = "4242"))
        val pId = repo.insertPayment(Payment(cardId = cId, title = "Минимальный платёж", amountCents = 15000, dueDateEpochMillis = System.currentTimeMillis() + 3_000_000))
        scheduleReminder(pId)
    } }

    suspend fun getPayment(id: Long) = repo.getPayment(id)

    fun createPayment(payment: Payment) { viewModelScope.launch {
        val id = repo.insertPayment(payment)
        scheduleReminder(id)
    } }

    fun updatePayment(payment: Payment) { viewModelScope.launch {
        repo.updatePayment(payment)
        // reschedule
        scheduleReminder(payment.id)
    } }

    fun deletePayment(payment: Payment) { viewModelScope.launch {
        repo.deletePayment(payment)
        cancelReminder(payment.id)
    } }

    fun createCard(card: Card) { viewModelScope.launch { repo.insertCard(card) } }

    private fun scheduleReminder(paymentId: Long) { viewModelScope.launch {
        val p = repo.getPayment(paymentId) ?: return@launch
        // compute delay: dueDate - reminderMinutesBefore - now
        val now = System.currentTimeMillis()
        val reminderMillis = p.reminderMinutesBefore * 60_000L
        val triggerAt = p.dueDateEpochMillis - reminderMillis
        val delay = max(0L, triggerAt - now)
        val work = OneTimeWorkRequestBuilder<com.example.paymentsapp.worker.PaymentReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("paymentId" to paymentId))
            .build()

        val wm = WorkManager.getInstance(getApplication())
        val uniqueName = "payment_work_$paymentId"
        wm.enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, work)
    } }

    private fun cancelReminder(paymentId: Long) {
        val wm = WorkManager.getInstance(getApplication())
        val uniqueName = "payment_work_$paymentId"
        wm.cancelUniqueWork(uniqueName)
    }

    // Export payments to CSV and return path (suspend)
    suspend fun exportPaymentsToCsv(context: Context): String {
        val list = payments.first()
        return CsvUtil.exportPayments(context, list)
    }

    // Import payments from external files dir file named "payments_import.csv" if exists
    suspend fun importPaymentsFromCsv(context: Context): Int {
        val path = CsvUtil.getImportPath(context)
        val inserted = CsvUtil.importPayments(context, path, repo)
        return inserted
    }
}
