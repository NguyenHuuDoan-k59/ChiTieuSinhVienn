package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ExpenseCategory
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.MonthSelectorBar
import com.example.ui.theme.LocalFinanceColors
import com.example.util.Formatters
import com.example.viewmodel.CategoryStat
import com.example.viewmodel.ExpenseUiState
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    uiState: ExpenseUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToCurrentMonth: () -> Unit,
    onAddExpense: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember(uiState.selectedMonth, uiState.categoryStats) {
        mutableStateOf<ExpenseCategory?>(null)
    }

    val activeStat = selectedCategory?.let { cat ->
        uiState.categoryStats.firstOrNull { it.category == cat }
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

            if (uiState.categoryStats.isEmpty()) {
                item(key = "empty_stats") {
                    EmptyLedgerState(
                        title = stringResource(R.string.empty_stats_title),
                        subtitle = stringResource(R.string.empty_stats_subtitle),
                        actionLabel = stringResource(R.string.add_transaction),
                        onAction = onAddExpense,
                    )
                }
            } else {
                item(key = "donut_card") {
                    DonutChartCard(
                        totalExpense = uiState.totalExpense,
                        stats = uiState.categoryStats,
                        activeStat = activeStat,
                        onClearSelection = { selectedCategory = null },
                    )
                }

                item(key = "insights_row") {
                    InsightsSummaryRow(
                        totalIncome = uiState.totalIncome,
                        totalExpense = uiState.totalExpense,
                        topStat = uiState.categoryStats.firstOrNull(),
                    )
                }

                item(key = "breakdown_header") {
                    Text(
                        text = stringResource(R.string.stats_breakdown_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                items(
                    items = uiState.categoryStats,
                    key = { it.category.key },
                ) { stat ->
                    CategoryBreakdownCard(
                        stat = stat,
                        isSelected = stat.category == selectedCategory,
                        onClick = {
                            selectedCategory = if (selectedCategory == stat.category) {
                                null
                            } else {
                                stat.category
                            }
                        },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

@Composable
private fun DonutChartCard(
    totalExpense: Double,
    stats: List<CategoryStat>,
    activeStat: CategoryStat?,
    onClearSelection: () -> Unit,
) {
    var startAnimation by remember { mutableStateOf(false) }
    LaunchedEffect(stats) {
        startAnimation = true
    }
    val sweepScale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "donut_sweep",
    )

    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Surface(
        onClick = onClearSelection,
        enabled = activeStat != null,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_donut_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val baseStroke = 26.dp.toPx()
                    val selectedStroke = 33.dp.toPx()
                    val inset = selectedStroke / 2f + 4.dp.toPx()
                    val diameter = size.minDimension - inset * 2f
                    val arcSize = Size(diameter, diameter)
                    val topLeft = Offset(
                        (size.width - diameter) / 2f,
                        (size.height - diameter) / 2f,
                    )

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke),
                    )

                    var startAngle = -90f
                    val gapDegrees = if (stats.size > 1) 3.5f else 0f

                    stats.forEach { stat ->
                        val rawSweep = stat.percentage * 360f * sweepScale
                        val drawSweep = (rawSweep - gapDegrees).coerceAtLeast(1f)
                        val isHighlighted = activeStat == null || activeStat.category == stat.category
                        val strokeWidth = if (activeStat?.category == stat.category) {
                            selectedStroke
                        } else {
                            baseStroke
                        }

                        drawArc(
                            color = stat.category.color.copy(alpha = if (isHighlighted) 1f else 0.28f),
                            startAngle = startAngle + gapDegrees / 2f,
                            sweepAngle = drawSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                        )
                        startAngle += rawSweep
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 34.dp),
                ) {
                    if (activeStat != null) {
                        Text(
                            text = stringResource(activeStat.category.labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            color = activeStat.category.color,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = Formatters.formatCompactAmount(activeStat.amount),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = "${(activeStat.percentage * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.stats_total_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = Formatters.formatCompactAmount(totalExpense),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = Formatters.formatVnd(totalExpense),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightsSummaryRow(
    totalIncome: Double,
    totalExpense: Double,
    topStat: CategoryStat?,
) {
    val financeColors = LocalFinanceColors.current
    val savingsRate = if (totalIncome > 0.0) {
        (((totalIncome - totalExpense) / totalIncome) * 100).roundToInt()
    } else {
        null
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (topStat != null) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = topStat.category.color.copy(alpha = 0.1f),
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(topStat.category.color.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoGraph,
                            contentDescription = null,
                            tint = topStat.category.color,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Chi nhiều nhất",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(topStat.category.labelRes),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = topStat.category.color,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.weight(1f),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (savingsRate != null && savingsRate >= 0) {
                                financeColors.incomeContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = null,
                        tint = if (savingsRate != null && savingsRate >= 0) {
                            financeColors.income
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.stats_income_ratio),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Text(
                        text = if (savingsRate != null) "$savingsRate%" else "—",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            savingsRate == null -> MaterialTheme.colorScheme.onSurfaceVariant
                            savingsRate >= 0 -> financeColors.income
                            else -> financeColors.expense
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(
    stat: CategoryStat,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val percentInt = (stat.percentage * 100f).roundToInt()

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) {
                stat.category.color
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            },
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("stats_category_${stat.category.key.lowercase()}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(stat.category.color.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = stat.category.icon,
                        contentDescription = stringResource(stat.category.labelRes),
                        tint = stat.category.color,
                        modifier = Modifier.size(21.dp),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(stat.category.labelRes),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.stats_transaction_count, stat.count),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.formatVnd(stat.amount),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "$percentInt%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = stat.category.color,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(stat.category.color.copy(alpha = 0.12f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(stat.percentage.coerceIn(0f, 1f))
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(stat.category.color),
                )
            }
        }
    }
}
