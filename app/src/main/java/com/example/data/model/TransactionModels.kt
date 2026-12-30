package com.example.data.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.CategoryEntertainmentColor
import com.example.ui.theme.CategoryFoodColor
import com.example.ui.theme.CategoryOtherColor
import com.example.ui.theme.CategoryStudyColor
import com.example.ui.theme.CategoryTransportColor

enum class TransactionType(val key: String) {
    EXPENSE("EXPENSE"),
    INCOME("INCOME");

    companion object {
        fun fromKey(key: String): TransactionType =
            entries.firstOrNull { it.key == key } ?: EXPENSE
    }
}

enum class ExpenseCategory(
    val key: String,
    @param:StringRes val labelRes: Int,
    val displayName: String,
    val icon: ImageVector,
    val color: Color,
) {
    FOOD(
        key = "FOOD",
        labelRes = R.string.category_food,
        displayName = "Ăn uống",
        icon = Icons.Rounded.Restaurant,
        color = CategoryFoodColor,
    ),
    TRANSPORT(
        key = "TRANSPORT",
        labelRes = R.string.category_transport,
        displayName = "Đi lại",
        icon = Icons.Rounded.DirectionsBus,
        color = CategoryTransportColor,
    ),
    STUDY(
        key = "STUDY",
        labelRes = R.string.category_study,
        displayName = "Học tập",
        icon = Icons.Rounded.MenuBook,
        color = CategoryStudyColor,
    ),
    ENTERTAINMENT(
        key = "ENTERTAINMENT",
        labelRes = R.string.category_entertainment,
        displayName = "Giải trí",
        icon = Icons.Rounded.SportsEsports,
        color = CategoryEntertainmentColor,
    ),
    OTHER(
        key = "OTHER",
        labelRes = R.string.category_other,
        displayName = "Khác",
        icon = Icons.Rounded.MoreHoriz,
        color = CategoryOtherColor,
    );

    companion object {
        fun fromKey(key: String): ExpenseCategory =
            entries.firstOrNull { it.key == key } ?: OTHER
    }
}

data class MonthPeriod(val year: Int, val monthZeroBased: Int) {
    val displayMonthNumber: Int get() = monthZeroBased + 1

    fun formatted(): String = "%02d/%d".format(displayMonthNumber, year)

    fun previous(): MonthPeriod =
        if (monthZeroBased == 0) MonthPeriod(year - 1, 11) else MonthPeriod(year, monthZeroBased - 1)

    fun next(): MonthPeriod =
        if (monthZeroBased == 11) MonthPeriod(year + 1, 0) else MonthPeriod(year, monthZeroBased + 1)
}
