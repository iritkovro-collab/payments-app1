
package com.example.paymentsapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.paymentsapp.data.Payment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun PaymentDetailScreen(paymentId: Long, vm: MainViewModel, onBack: () -> Unit) {
    var payment by remember { mutableStateOf<Payment?>(null) }

    LaunchedEffect(paymentId) {
        kotlinx.coroutines.withContext(Dispatchers.IO) { payment = vm.getPayment(paymentId) }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        if (payment == null) { Text("Загрузка...") ; return@Column }
        val p = payment!!
        val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault())
        Text("Название: " + p.title, style = MaterialTheme.typography.h6)
        Spacer(Modifier.height(8.dp))
        Text("Сумма: " + (p.amountCents / 100.0))
        Spacer(Modifier.height(8.dp))
        Text("Срок: " + fmt.format(Instant.ofEpochMilli(p.dueDateEpochMillis)))
        Spacer(Modifier.height(8.dp))
        Text("Напомнить за (мин): " + p.reminderMinutesBefore)
        Spacer(Modifier.height(16.dp))

        Row {
            Button(onClick = {
                // mark paid
                val updated = p.copy(isPaid = true)
                CoroutineScope(Dispatchers.IO).launch { vm.updatePayment(updated) }
                onBack()
            }) { Text("Отметить как оплачено") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                CoroutineScope(Dispatchers.IO).launch { vm.deletePayment(p) }
                onBack()
            }) { Text("Удалить") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onBack) { Text("Назад") }
        }
    }
}
