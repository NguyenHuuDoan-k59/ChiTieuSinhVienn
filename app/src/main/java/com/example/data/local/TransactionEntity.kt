package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.ExpenseCategory
import com.example.data.model.TransactionType

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["dateMillis"]),
        Index(value = ["type"]),
        Index(value = ["category"]),
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: String,
    val amount: Double,
    val category: String,
    val note: String,
    val dateMillis: Long,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val transactionType: TransactionType
        get() = TransactionType.fromKey(type)

    val expenseCategory: ExpenseCategory
        get() = ExpenseCategory.fromKey(category)
}
