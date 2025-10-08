package com.example.paymentsapp.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "payments",
    foreignKeys = [ForeignKey(entity = Card::class,
        parentColumns = ["id"], childColumns = ["cardId"],
        onDelete = ForeignKey.CASCADE)]
)
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardId: Long,
    val title: String,
    val amountCents: Long,
    val dueDateEpochMillis: Long,
    val recurrence: String? = null,
    val reminderMinutesBefore: Long = 24 * 60,
    val isPaid: Boolean = false
)
