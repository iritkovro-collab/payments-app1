package com.example.paymentsapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class Card(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val displayName: String,
    val bank: String? = null,
    val last4: String? = null,
    val colorHex: String? = null
)
