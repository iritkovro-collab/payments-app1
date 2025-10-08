package com.example.paymentsapp.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class Repository(private val db: AppDatabase) {
    fun payments(): Flow<List<Payment>> = db.paymentDao().getAllPayments()
    suspend fun getPayment(id: Long) = db.paymentDao().getPayment(id)
    suspend fun insertPayment(p: Payment) = db.paymentDao().insertPayment(p)
    suspend fun updatePayment(p: Payment) = db.paymentDao().updatePayment(p)
    suspend fun deletePayment(p: Payment) = db.paymentDao().deletePayment(p)

    fun cards(): Flow<List<Card>> = db.cardDao().getAllCards()
    suspend fun insertCard(c: Card) = db.cardDao().insertCard(c)

    companion object {
        fun create(context: Context) = Repository(AppDatabase.getInstance(context))
    }
}
