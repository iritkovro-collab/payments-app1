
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
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun CreatePaymentScreen(onDone: () -> Unit, vm: MainViewModel) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var dueDateText by remember { mutableStateOf(LocalDate.now().toString()) } // yyyy-MM-dd
    var reminderMinutes by remember { mutableStateOf("1440") } // default 1 day

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Название платежа") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Сумма (в рублях) — например 1234.56") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = dueDateText, onValueChange = { dueDateText = it }, label = { Text("Дата срока (yyyy-MM-dd)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = reminderMinutes, onValueChange = { reminderMinutes = it }, label = { Text("Напомнить за N минут (по умолчанию 1440 = 1 день)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onDone) { Text("Отмена") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                // validate and create
                val amtCents = try { (amount.toDouble() * 100).toLong() } catch(e: Exception) { 0L }
                val epoch = try { java.time.LocalDate.parse(dueDateText).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() } catch(e: Exception) { System.currentTimeMillis() }
                val remMin = try { reminderMinutes.toLong() } catch(e: Exception) { 1440L }
                // create simple card id 1 (use or create)
                CoroutineScope(Dispatchers.IO).launch {
                    // Ensure there is a card with id 1; naive approach: insert a card (it will get id auto-generated)
                    // For simplicity, we use cardId = 1; user can modify later.
                    vm.createPayment(Payment(cardId = 1, title = title.ifBlank { "Платёж" }, amountCents = amtCents, dueDateEpochMillis = epoch, reminderMinutesBefore = remMin))
                }
                onDone()
            }) { Text("Сохранить") }
        }
    }
}
