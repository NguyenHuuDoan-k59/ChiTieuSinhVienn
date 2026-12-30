package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.local.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.repository.TransactionRepository
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.TransactionFormSheet
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.ChiTieuSinhVienTheme
import com.example.viewmodel.ExpenseEvent
import com.example.viewmodel.ExpenseViewModel

private enum class AppTab(
    @param:StringRes val labelRes: Int,
    @param:StringRes val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    OVERVIEW(
        labelRes = R.string.nav_overview,
        titleRes = R.string.app_name,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_overview",
    ),
    TRANSACTIONS(
        labelRes = R.string.nav_transactions,
        titleRes = R.string.nav_transactions,
        selectedIcon = Icons.Rounded.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong,
        testTag = "nav_tab_transactions",
    ),
    STATS(
        labelRes = R.string.nav_stats,
        titleRes = R.string.stats_title,
        selectedIcon = Icons.Rounded.PieChart,
        unselectedIcon = Icons.Outlined.PieChartOutline,
        testTag = "nav_tab_stats",
    ),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = TransactionRepository(database.transactionDao())
        val factory = ExpenseViewModel.Factory(repository)

        setContent {
            ChiTieuSinhVienTheme {
                val expenseViewModel: ExpenseViewModel = viewModel(factory = factory)
                ChiTieuSinhVienApp(viewModel = expenseViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChiTieuSinhVienApp(
    viewModel: ExpenseViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var currentTabName by rememberSaveable { mutableStateOf(AppTab.OVERVIEW.name) }
    val currentTab = AppTab.valueOf(currentTabName)

    var showFormSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var initialFormType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var pendingDeleteTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    BackHandler(enabled = currentTab != AppTab.OVERVIEW) {
        currentTabName = AppTab.OVERVIEW.name
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            val messageRes = when (event) {
                ExpenseEvent.Added -> R.string.msg_added
                ExpenseEvent.Updated -> R.string.msg_updated
                ExpenseEvent.Deleted -> R.string.msg_deleted
            }
            snackbarHostState.showSnackbar(context.getString(messageRes))
        }
    }

    fun openAddForm(type: TransactionType = TransactionType.EXPENSE) {
        editingTransaction = null
        initialFormType = type
        showFormSheet = true
    }

    fun openEditForm(transaction: TransactionEntity) {
        editingTransaction = transaction
        initialFormType = transaction.transactionType
        showFormSheet = true
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Vertical + WindowInsetsSides.Start
                        )
                    ),
                    header = {
                        FloatingActionButton(
                            onClick = { openAddForm(TransactionType.EXPENSE) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .padding(top = 8.dp, bottom = 12.dp)
                                .testTag("rail_add_fab"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.add_transaction),
                            )
                        }
                    },
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = tab == currentTab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTabName = tab.name },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = stringResource(tab.labelRes),
                                )
                            },
                            label = { Text(stringResource(tab.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                            modifier = Modifier.testTag(tab.testTag),
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = stringResource(currentTab.titleRes),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    )
                },
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                floatingActionButton = {
                    if (!useNavigationRail) {
                        FloatingActionButton(
                            onClick = { openAddForm(TransactionType.EXPENSE) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("add_transaction_fab"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.add_transaction),
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTabName = tab.name },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) {
                                                tab.selectedIcon
                                            } else {
                                                tab.unselectedIcon
                                            },
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            fontWeight = if (selected) {
                                                FontWeight.SemiBold
                                            } else {
                                                FontWeight.Normal
                                            },
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_content",
                    ) { tab ->
                        when (tab) {
                            AppTab.OVERVIEW -> OverviewScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::selectPreviousMonth,
                                onNextMonth = viewModel::selectNextMonth,
                                onJumpToCurrentMonth = viewModel::jumpToCurrentMonth,
                                onQuickAdd = ::openAddForm,
                                onEditTransaction = ::openEditForm,
                                onRequestDelete = { pendingDeleteTransaction = it },
                                onSeeAllTransactions = { currentTabName = AppTab.TRANSACTIONS.name },
                                onSeeStats = { currentTabName = AppTab.STATS.name },
                            )

                            AppTab.TRANSACTIONS -> TransactionsScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::selectPreviousMonth,
                                onNextMonth = viewModel::selectNextMonth,
                                onJumpToCurrentMonth = viewModel::jumpToCurrentMonth,
                                onFilterChange = viewModel::setFilter,
                                onSearchChange = viewModel::setSearchQuery,
                                onAddClick = { openAddForm(TransactionType.EXPENSE) },
                                onEditTransaction = ::openEditForm,
                                onRequestDelete = { pendingDeleteTransaction = it },
                            )

                            AppTab.STATS -> StatsScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::selectPreviousMonth,
                                onNextMonth = viewModel::selectNextMonth,
                                onJumpToCurrentMonth = viewModel::jumpToCurrentMonth,
                                onAddExpense = { openAddForm(TransactionType.EXPENSE) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormSheet) {
        TransactionFormSheet(
            editingTransaction = editingTransaction,
            initialType = initialFormType,
            onSave = { type, amount, category, note, dateMillis ->
                viewModel.saveTransaction(
                    existing = editingTransaction,
                    type = type,
                    amount = amount,
                    category = category,
                    note = note,
                    dateMillis = dateMillis,
                )
                showFormSheet = false
                editingTransaction = null
            },
            onDismiss = {
                showFormSheet = false
                editingTransaction = null
            },
        )
    }

    pendingDeleteTransaction?.let { target ->
        DeleteConfirmDialog(
            transaction = target,
            onConfirm = {
                viewModel.deleteTransaction(target)
                pendingDeleteTransaction = null
            },
            onDismiss = { pendingDeleteTransaction = null },
        )
    }
}
