package com.example.data.repository

import com.example.data.local.TransactionDao
import com.example.data.local.TransactionEntity
import kotlinx.coroutines.flow.Flow

class TransactionRepository(
    private val dao: TransactionDao
) {
    val allTransactions: Flow<List<TransactionEntity>> = dao.observeAll()

    fun observeTransactionsInMonth(startMillis: Long, endMillis: Long): Flow<List<TransactionEntity>> =
        dao.observeByDateRange(startMillis, endMillis)

    suspend fun addTransaction(transaction: TransactionEntity): Long = dao.insert(transaction)

    suspend fun updateTransaction(transaction: TransactionEntity) = dao.update(transaction)

    suspend fun deleteTransaction(transaction: TransactionEntity) = dao.delete(transaction)
}
