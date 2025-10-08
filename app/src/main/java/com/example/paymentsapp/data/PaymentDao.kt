package com.example.paymentsapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY dueDateEpochMillis")
    fun getAllPayments(): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE id = :id LIMIT 1")
    suspend fun getPayment(id: Long): Payment?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(p: Payment): Long

    @Update
    suspend fun updatePayment(p: Payment)

    @Delete
    suspend fun deletePayment(p: Payment)
}
