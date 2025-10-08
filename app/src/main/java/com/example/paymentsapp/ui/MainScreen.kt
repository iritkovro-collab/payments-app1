
package com.example.paymentsapp.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.paymentsapp.data.Payment
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

@Composable
fun MainScreen(vm: MainViewModel = viewModel()) {
    when (val s = vm.screenState) {
        is ScreenState.List -> ListScreen(vm)
        is ScreenState.Create -> CreatePaymentScreen(onDone = { vm.navigateTo(ScreenState.List) }, vm = vm)
        is ScreenState.Detail -> PaymentDetailScreen(paymentId = s.paymentId, vm = vm, onBack = { vm.navigateTo(ScreenState.List) })
        is ScreenState.Cards -> CardListScreen(vm)
        is ScreenState.CreateCard -> CreateCardScreen(onDone = { vm.navigateTo(ScreenState.Cards) }, vm = vm)
    }
}

@Composable
fun ListScreen(vm: MainViewModel) {
    val payments by vm.payments
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Платежи по картам") },
                actions = {
                    IconButton(onClick = { vm.navigateTo(ScreenState.Cards) }) { Text("Карты") }
                    IconButton(onClick = {
                        scope.launch {
                            val path = vm.exportPaymentsToCsv(context)
                            // share via intent
                            val intent = Intent(Intent.ACTION_SEND)
                            intent.type = "text/csv"
                            intent.putExtra(Intent.EXTRA_STREAM, androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".fileprovider", java.io.File(path)))
                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            context.startActivity(Intent.createChooser(intent, "Поделиться CSV"))
                        }
                    }) { Text("Экспорт") }
                    IconButton(onClick = {
                        scope.launch {
                            val count = vm.importPaymentsFromCsv(context)
                        }
                    }) { Text("Импорт") }
                })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { vm.navigateTo(ScreenState.Create) }) { Text("+") }
        }
    ) { padding ->
        PaymentsList(modifier = Modifier.padding(padding), payments = payments, onClick = { vm.navigateTo(ScreenState.Detail(it.id)) })
    }
}

@Composable
fun PaymentsList(modifier: Modifier = Modifier, payments: List<Payment>, onClick: (Payment) -> Unit) {
    if (payments.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Пусто — нажмите + чтобы добавить")
        }
        return
    }
    LazyColumn(modifier = modifier.fillMaxSize().padding(8.dp)) {
        items(payments) { p ->
            Card(modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .clickable { onClick(p) }) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = p.title, style = MaterialTheme.typography.h6)
                        Text(text = "Сумма: ${p.amountCents / 100.0}", style = MaterialTheme.typography.body2)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault())
                        Text(text = fmt.format(Instant.ofEpochMilli(p.dueDateEpochMillis)), style = MaterialTheme.typography.body2)
                        if (p.isPaid) Text("Оплачено", style = MaterialTheme.typography.caption)
                    }
                }
            }
        }
    }
}
