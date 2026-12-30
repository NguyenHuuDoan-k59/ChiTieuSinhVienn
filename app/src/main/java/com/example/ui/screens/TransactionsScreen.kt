package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.model.TransactionType
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.TransactionItemCard
import com.example.ui.theme.LocalFinanceColors
import com.example.util.Formatters
import com.example.viewmodel.ExpenseUiState
import com.example.viewmodel.TransactionFilter

@Composable
fun TransactionsScreen(
    uiState: ExpenseUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToCurrentMonth: () -> Unit,
    onFilterChange: (TransactionFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onRequestDelete: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val financeColors = LocalFinanceColors.current
    val grouped = remember(uiState.filteredTransactions) {
        uiState.filteredTransactions.groupBy { Formatters.startOfDayMillis(it.dateMillis) }
    }
    val filteredTotal = remember(uiState.filteredTransactions, uiState.filter) {
        when (uiState.filter) {
            TransactionFilter.ALL -> uiState.filteredTransactions.sumOf {
                if (it.transactionType == TransactionType.INCOME) it.amount else -it.amount
            }
            TransactionFilter.EXPENSE -> uiState.filteredTransactions.sumOf { it.amount }
            TransactionFilter.INCOME -> uiState.filteredTransactions.sumOf { it.amount }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "month_selector") {
                MonthSelectorBar(
                    selectedMonth = uiState.selectedMonth,
                    isCurrentMonth = uiState.isCurrentMonth,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onJumpToCurrentMonth = onJumpToCurrentMonth,
                )
            }

            item(key = "search_field") {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.testTag("clear_search_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.clear_search),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_transactions_input"),
                )
            }

            item(key = "filter_chips") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChipItem(
                        label = stringResource(R.string.filter_all),
                        selected = uiState.filter == TransactionFilter.ALL,
                        onClick = { onFilterChange(TransactionFilter.ALL) },
                        modifier = Modifier.testTag("filter_chip_all"),
                    )
                    FilterChipItem(
                        label = stringResource(R.string.type_expense),
                        selected = uiState.filter == TransactionFilter.EXPENSE,
                        onClick = { onFilterChange(TransactionFilter.EXPENSE) },
                        modifier = Modifier.testTag("filter_chip_expense"),
                    )
                    FilterChipItem(
                        label = stringResource(R.string.type_income),
                        selected = uiState.filter == TransactionFilter.INCOME,
                        onClick = { onFilterChange(TransactionFilter.INCOME) },
                        modifier = Modifier.testTag("filter_chip_income"),
                    )
                }
            }

            if (uiState.filteredTransactions.isNotEmpty()) {
                item(key = "summary_strip") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.stats_transaction_count,
                                    uiState.filteredTransactions.size,
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val sumColor = when (uiState.filter) {
                                TransactionFilter.EXPENSE -> financeColors.expense
                                TransactionFilter.INCOME -> financeColors.income
                                TransactionFilter.ALL -> if (filteredTotal >= 0) {
                                    financeColors.income
                                } else {
                                    financeColors.expense
                                }
                            }
                            Text(
                                text = Formatters.formatVnd(filteredTotal),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = sumColor,
                            )
                        }
                    }
                }
            }

            if (uiState.filteredTransactions.isEmpty()) {
                item(key = "empty_transactions") {
                    val hasAnyInMonth = uiState.monthTransactions.isNotEmpty()
                    EmptyLedgerState(
                        title = stringResource(
                            if (hasAnyInMonth) R.string.empty_filter_title
                            else R.string.empty_transactions_title
                        ),
                        subtitle = stringResource(
                            if (hasAnyInMonth) R.string.empty_filter_subtitle
                            else R.string.empty_transactions_subtitle
                        ),
                        actionLabel = if (!hasAnyInMonth) stringResource(R.string.add_transaction) else null,
                        onAction = if (!hasAnyInMonth) onAddClick else null,
                    )
                }
            } else {
                grouped.forEach { (dayStartMillis, dayItems) ->
                    item(key = "header_$dayStartMillis") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = Formatters.formatDateFriendly(dayStartMillis),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = Formatters.formatDate(dayStartMillis),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            )
                        }
                    }
                    items(
                        items = dayItems,
                        key = { it.id },
                    ) { transaction ->
                        TransactionItemCard(
                            transaction = transaction,
                            onEdit = { onEditTransaction(transaction) },
                            onDelete = { onRequestDelete(transaction) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            null
        },
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    )
}
