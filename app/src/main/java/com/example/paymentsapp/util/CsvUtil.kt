
package com.example.paymentsapp.util

import android.content.Context
import com.example.paymentsapp.data.Payment
import com.example.paymentsapp.data.Repository
import java.io.File
import java.io.FileWriter
import java.io.BufferedReader
import java.io.FileReader

object CsvUtil {
    fun exportPayments(context: Context, payments: List<Payment>): String {
        val dir = context.getExternalFilesDir(null) ?: context.filesDir
        val out = File(dir, "payments_export.csv")
        FileWriter(out).use { w ->
            w.append("id,title,amount_cents,due_epoch,recurrence,reminder_minutes,is_paid\n")
            payments.forEach { p ->
                w.append("${p.id},")
                w.append(p.title.replace(",", " ") + ",")
                w.append(p.amountCents.toString() + ",")
                w.append(p.dueDateEpochMillis.toString() + ",")
                w.append((p.recurrence ?: "") + ",")
                w.append(p.reminderMinutesBefore.toString() + ",")
                w.append((if (p.isPaid) "1" else "0") + "\n")
            }
        }
        return out.absolutePath
    }

    fun getImportPath(context: Context): String {
        val dir = context.getExternalFilesDir(null) ?: context.filesDir
        val f = File(dir, "payments_import.csv")
        return f.absolutePath
    }

    // import CSV: expects same columns as export, returns number of inserted rows
    fun importPayments(context: Context, path: String, repo: Repository): Int {
        val file = File(path)
        if (!file.exists()) return 0
        var inserted = 0
        BufferedReader(FileReader(file)).use { r ->
            var header = r.readLine() // skip header
            var line = r.readLine()
            while (line != null) {
                val parts = line.split(',')
                try {
                    // simple parsing: id,title,amount_cents,due_epoch,recurrence,reminder_minutes,is_paid
                    val title = if (parts.size > 1) parts[1] else "Импорт"
                    val amount = if (parts.size > 2) parts[2].toLongOrNull() ?: 0L else 0L
                    val due = if (parts.size > 3) parts[3].toLongOrNull() ?: System.currentTimeMillis() else System.currentTimeMillis()
                    val rem = if (parts.size > 5) parts[5].toLongOrNull() ?: 1440L else 1440L
                    // create payment with demo card id = first card if exists (repo.cards() can't be accessed here), use cardId = 1
                    val p = Payment(cardId = 1, title = title, amountCents = amount, dueDateEpochMillis = due, reminderMinutesBefore = rem)
                    // Insert via repository (synchronously - optimistic)
                    // Note: repo insertion must be called from background thread by caller (ViewModel)
                    repo.insertPayment(p)
                    inserted++
                } catch (e: Exception) {
                    // skip bad lines
                }
                line = r.readLine()
            }
        }
        return inserted
    }
}
