
package com.example.paymentsapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.paymentsapp.data.Card

@Composable
fun CardListScreen(vm: MainViewModel = viewModel()) {
    val cards by vm.cards
    Column {
        TopAppBar(title = { Text("Карты") })
        if (cards.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Нет карт") }
            return@Column
        }
        LazyColumn(Modifier.fillMaxSize().padding(8.dp)) {
            items(cards) { c ->
                Card(Modifier.fillMaxWidth().padding(6.dp).clickable { /* maybe edit */ }) {
                    Column(Modifier.padding(12.dp)) {
                        Text(c.displayName, style = MaterialTheme.typography.h6)
                        Text(c.bank ?: "", style = MaterialTheme.typography.body2)
                    }
                }
            }
        }
    }
}
