package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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

@Composable
fun OverviewScreen(
    uiState: ExpenseUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToCurrentMonth: () -> Unit,
    onQuickAdd: (TransactionType) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onRequestDelete: (TransactionEntity) -> Unit,
    onSeeAllTransactions: () -> Unit,
    onSeeStats: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val recentTransactions = uiState.monthTransactions.take(5)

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
            verticalArrangement = Arrangement.spacedBy(14.dp),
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

            item(key = "balance_hero") {
                BalanceHeroCard(
                    monthLabel = uiState.selectedMonth.formatted(),
                    balance = uiState.balance,
                    totalIncome = uiState.totalIncome,
                    totalExpense = uiState.totalExpense,
                    onTapStats = onSeeStats,
                )
            }

            item(key = "quick_actions") {
                QuickActionsRow(
                    onAddExpense = { onQuickAdd(TransactionType.EXPENSE) },
                    onAddIncome = { onQuickAdd(TransactionType.INCOME) },
                )
            }

            item(key = "recent_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.recent_transactions),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (uiState.monthTransactions.isNotEmpty()) {
                        TextButton(
                            onClick = onSeeAllTransactions,
                            modifier = Modifier.testTag("see_all_transactions_button"),
                        ) {
                            Text(text = stringResource(R.string.see_all))
                        }
                    }
                }
            }

            if (recentTransactions.isEmpty()) {
                item(key = "empty_overview") {
                    EmptyLedgerState(
                        title = stringResource(R.string.empty_transactions_title),
                        subtitle = stringResource(R.string.empty_transactions_subtitle),
                        actionLabel = stringResource(R.string.add_transaction),
                        onAction = { onQuickAdd(TransactionType.EXPENSE) },
                    )
                }
            } else {
                items(
                    items = recentTransactions,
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

@Composable
private fun BalanceHeroCard(
    monthLabel: String,
    balance: Double,
    totalIncome: Double,
    totalExpense: Double,
    onTapStats: () -> Unit,
) {
    val financeColors = LocalFinanceColors.current
    val gradient = Brush.linearGradient(
        colors = listOf(
            financeColors.heroStart,
            financeColors.heroMid,
            financeColors.heroEnd,
        )
    )
    val spendRatio = if (totalIncome > 0.0) {
        (totalExpense / totalIncome).coerceIn(0.0, 1.0).toFloat()
    } else if (totalExpense > 0.0) {
        1f
    } else {
        0f
    }

    Surface(
        onClick = onTapStats,
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("balance_hero_card"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient),
        ) {
            // Subtle decorative geometric arcs
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = size.maxDimension * 0.42f,
                    center = Offset(size.width * 0.96f, size.height * 0.06f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.05f),
                    radius = size.maxDimension * 0.28f,
                    center = Offset(size.width * 0.06f, size.height * 1.02f),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Wallet,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.balance_card_title, monthLabel),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }

                    Icon(
                        imageVector = Icons.Rounded.TrendingUp,
                        contentDescription = stringResource(R.string.nav_stats),
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = Formatters.formatVnd(balance),
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("balance_amount_text"),
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HeroSummaryMetric(
                        label = stringResource(R.string.total_income),
                        amountText = Formatters.formatVnd(totalIncome),
                        isIncome = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("total_income_card"),
                    )
                    HeroSummaryMetric(
                        label = stringResource(R.string.total_expense),
                        amountText = Formatters.formatVnd(totalExpense),
                        isIncome = false,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("total_expense_card"),
                    )
                }

                if (totalIncome > 0.0 || totalExpense > 0.0) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(spendRatio)
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (spendRatio >= 0.9f) Color(0xFFFCA5A5) else Color(0xFFFDE68A)
                                ),
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    val caption = if (totalIncome > 0.0) {
                        val pct = ((totalExpense / totalIncome) * 100).toInt()
                        "Đã chi $pct% so với tổng thu tháng"
                    } else {
                        stringResource(R.string.stats_no_income_note)
                    }
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroSummaryMetric(
    label: String,
    amountText: String,
    isIncome: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.14f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            if (isIncome) Color(0xFF34D399).copy(alpha = 0.28f)
                            else Color(0xFFFCA5A5).copy(alpha = 0.28f)
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isIncome) {
                            Icons.Rounded.ArrowDownward
                        } else {
                            Icons.Rounded.ArrowUpward
                        },
                        contentDescription = null,
                        tint = if (isIncome) Color(0xFFA7F3D0) else Color(0xFFFECACA),
                        modifier = Modifier.size(13.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.9f),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickActionsRow(
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit,
) {
    val financeColors = LocalFinanceColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            onClick = onAddExpense,
            shape = RoundedCornerShape(16.dp),
            color = financeColors.expenseContainer.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, financeColors.expense.copy(alpha = 0.25f)),
            modifier = Modifier
                .weight(1f)
                .testTag("quick_add_expense_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = null,
                    tint = financeColors.expense,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Thêm khoản chi",
                    style = MaterialTheme.typography.labelLarge,
                    color = financeColors.expense,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }

        Surface(
            onClick = onAddIncome,
            shape = RoundedCornerShape(16.dp),
            color = financeColors.incomeContainer.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, financeColors.income.copy(alpha = 0.25f)),
            modifier = Modifier
                .weight(1f)
                .testTag("quick_add_income_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowDownward,
                    contentDescription = null,
                    tint = financeColors.income,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Thêm khoản thu",
                    style = MaterialTheme.typography.labelLarge,
                    color = financeColors.income,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}
