
package com.example.paymentsapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.paymentsapp.data.Card
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun CreateCardScreen(onDone: () -> Unit, vm: MainViewModel) {
    var name by remember { mutableStateOf("") }
    var bank by remember { mutableStateOf("") }
    var last4 by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Имя карты (например Visa ****4242)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = bank, onValueChange = { bank = it }, label = { Text("Банк") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = last4, onValueChange = { last4 = it }, label = { Text("Последние 4 цифры") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onDone) { Text("Отмена") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                CoroutineScope(Dispatchers.IO).launch {
                    vm.createCard(Card(displayName = if (name.isBlank()) "Карта" else name, bank = bank, last4 = last4))
                }
                onDone()
            }) { Text("Сохранить") }
        }
    }
}
