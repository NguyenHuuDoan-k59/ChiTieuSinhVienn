package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.TransactionEntity
import com.example.data.model.ExpenseCategory
import com.example.data.model.MonthPeriod
import com.example.data.model.TransactionType
import com.example.data.repository.TransactionRepository
import com.example.util.Formatters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TransactionFilter {
    ALL, EXPENSE, INCOME
}

data class CategoryStat(
    val category: ExpenseCategory,
    val amount: Double,
    val percentage: Float,
    val count: Int,
)

data class ExpenseUiState(
    val selectedMonth: MonthPeriod = Formatters.currentMonthPeriod(),
    val isCurrentMonth: Boolean = true,
    val filter: TransactionFilter = TransactionFilter.ALL,
    val searchQuery: String = "",
    val monthTransactions: List<TransactionEntity> = emptyList(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val categoryStats: List<CategoryStat> = emptyList(),
    val isLoading: Boolean = true,
)

sealed interface ExpenseEvent {
    data object Added : ExpenseEvent
    data object Updated : ExpenseEvent
    data object Deleted : ExpenseEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val currentMonth = Formatters.currentMonthPeriod()
    private val selectedMonthFlow = MutableStateFlow(currentMonth)
    private val filterFlow = MutableStateFlow(TransactionFilter.ALL)
    private val searchQueryFlow = MutableStateFlow("")

    private val _events = MutableSharedFlow<ExpenseEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<ExpenseEvent> = _events.asSharedFlow()

    private val monthTransactionsFlow = selectedMonthFlow.flatMapLatest { month ->
        val (startMillis, endMillis) = Formatters.monthRangeMillis(month)
        repository.observeTransactionsInMonth(startMillis, endMillis)
    }

    val uiState: StateFlow<ExpenseUiState> = combine(
        selectedMonthFlow,
        filterFlow,
        searchQueryFlow,
        monthTransactionsFlow
    ) { month, filter, query, transactions ->
        val totalIncome = transactions
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount }
        val totalExpense = transactions
            .filter { it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount }

        val normalizedQuery = query.trim().lowercase()
        val filtered = transactions.filter { entity ->
            val matchesType = when (filter) {
                TransactionFilter.ALL -> true
                TransactionFilter.EXPENSE -> entity.transactionType == TransactionType.EXPENSE
                TransactionFilter.INCOME -> entity.transactionType == TransactionType.INCOME
            }
            val matchesQuery = if (normalizedQuery.isEmpty()) {
                true
            } else {
                entity.note.lowercase().contains(normalizedQuery) ||
                    entity.expenseCategory.displayName.lowercase().contains(normalizedQuery)
            }
            matchesType && matchesQuery
        }

        val expenseTransactions = transactions.filter {
            it.transactionType == TransactionType.EXPENSE
        }
        val groupedByCategory = expenseTransactions.groupBy { it.expenseCategory }
        val categoryStats = groupedByCategory.entries
            .map { (category, list) ->
                val sum = list.sumOf { it.amount }
                val pct = if (totalExpense > 0.0) (sum / totalExpense).toFloat() else 0f
                CategoryStat(
                    category = category,
                    amount = sum,
                    percentage = pct,
                    count = list.size
                )
            }
            .sortedByDescending { it.amount }

        ExpenseUiState(
            selectedMonth = month,
            isCurrentMonth = month == currentMonth,
            filter = filter,
            searchQuery = query,
            monthTransactions = transactions,
            filteredTransactions = filtered,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            balance = totalIncome - totalExpense,
            categoryStats = categoryStats,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpenseUiState(selectedMonth = currentMonth, isLoading = true)
    )

    fun selectPreviousMonth() {
        selectedMonthFlow.value = selectedMonthFlow.value.previous()
    }

    fun selectNextMonth() {
        selectedMonthFlow.value = selectedMonthFlow.value.next()
    }

    fun jumpToCurrentMonth() {
        selectedMonthFlow.value = currentMonth
    }

    fun setFilter(filter: TransactionFilter) {
        filterFlow.value = filter
    }

    fun setSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun saveTransaction(
        existing: TransactionEntity?,
        type: TransactionType,
        amount: Double,
        category: ExpenseCategory,
        note: String,
        dateMillis: Long,
    ) {
        require(amount > 0.0 && amount.isFinite()) { "Amount must be greater than 0" }
        val normalizedDate = Formatters.normalizeToLocalNoon(dateMillis)
        val cleanNote = note.trim()
        viewModelScope.launch {
            if (existing == null) {
                repository.addTransaction(
                    TransactionEntity(
                        type = type.key,
                        amount = amount,
                        category = category.key,
                        note = cleanNote,
                        dateMillis = normalizedDate,
                        createdAt = System.currentTimeMillis(),
                    )
                )
                _events.emit(ExpenseEvent.Added)
            } else {
                repository.updateTransaction(
                    existing.copy(
                        type = type.key,
                        amount = amount,
                        category = category.key,
                        note = cleanNote,
                        dateMillis = normalizedDate,
                    )
                )
                _events.emit(ExpenseEvent.Updated)
            }
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            _events.emit(ExpenseEvent.Deleted)
        }
    }

    class Factory(
        private val repository: TransactionRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
                return ExpenseViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
