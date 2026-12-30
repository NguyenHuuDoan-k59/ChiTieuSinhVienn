package com.example.util

import com.example.data.model.MonthPeriod
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object Formatters {
    private val vietnameseLocale = Locale("vi", "VN")

    private val currencySymbols = DecimalFormatSymbols(vietnameseLocale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val vndFormatter = DecimalFormat("#,###", currencySymbols)

    private val vndDecimalFormatter = DecimalFormat("#,##0.##", currencySymbols)

    fun formatVnd(amount: Double, includeSign: Boolean = false, isIncome: Boolean = false): String {
        val absolute = abs(amount)
        val formattedNumber = if (absolute % 1.0 == 0.0) {
            vndFormatter.format(absolute)
        } else {
            vndDecimalFormatter.format(absolute)
        }
        val sign = when {
            includeSign && isIncome -> "+"
            includeSign && !isIncome -> "-"
            amount < 0.0 -> "-"
            else -> ""
        }
        return "$sign$formattedNumber ₫"
    }

    fun formatCompactAmount(amount: Double): String {
        val absolute = abs(amount)
        return when {
            absolute >= 1_000_000_000 -> "${trimTrailingZero(absolute / 1_000_000_000.0)} tỷ"
            absolute >= 1_000_000 -> "${trimTrailingZero(absolute / 1_000_000.0)} tr"
            absolute >= 1_000 -> "${trimTrailingZero(absolute / 1_000.0)}k"
            else -> vndFormatter.format(absolute)
        }
    }

    private fun trimTrailingZero(value: Double): String {
        val formatted = String.format(Locale.US, "%.1f", value)
        return formatted.removeSuffix(".0").replace('.', ',')
    }

    fun formatDate(millis: Long): String {
        val formatter = SimpleDateFormat("dd/MM/yyyy", vietnameseLocale)
        return formatter.format(Date(millis))
    }

    fun formatDateFriendly(millis: Long): String {
        val today = startOfDayMillis(System.currentTimeMillis())
        val target = startOfDayMillis(millis)
        val oneDayMs = 24L * 60L * 60L * 1000L
        return when {
            target == today -> "Hôm nay"
            target == today - oneDayMs -> "Hôm qua"
            else -> formatDate(millis)
        }
    }

    fun currentMonthPeriod(): MonthPeriod {
        val cal = Calendar.getInstance()
        return MonthPeriod(
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH)
        )
    }

    fun monthRangeMillis(period: MonthPeriod): Pair<Long, Long> {
        val startCal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, period.year)
            set(Calendar.MONTH, period.monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = (startCal.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
        }
        return startCal.timeInMillis to endCal.timeInMillis
    }

    fun normalizeToLocalNoon(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun localMillisToUtcDatePickerMillis(localMillis: Long): Long {
        val localCal = Calendar.getInstance().apply { timeInMillis = localMillis }
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(Calendar.YEAR, localCal.get(Calendar.YEAR))
            set(Calendar.MONTH, localCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, localCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 12)
        }
        return utcCal.timeInMillis
    }

    fun utcDatePickerMillisToLocalNoon(utcMillis: Long): Long {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        val localCal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
            set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 12)
        }
        return localCal.timeInMillis
    }

    fun startOfDayMillis(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun parseAmountInput(raw: String): Double? {
        val trimmed = raw.trim()
            .replace("₫", "")
            .replace("đ", "")
            .replace(" ", "")
        if (trimmed.isEmpty()) return null

        // Support Vietnamese grouping dots (e.g. 35.000) or plain digits (35000) or decimal comma (35,5)
        val normalized = when {
            trimmed.contains('.') && trimmed.contains(',') -> {
                trimmed.replace(".", "").replace(',', '.')
            }
            trimmed.contains(',') -> {
                // Single comma with 3 digits after could be thousands separator, else decimal
                val parts = trimmed.split(',')
                if (parts.size == 2 && parts[1].length <= 2) {
                    trimmed.replace(',', '.')
                } else {
                    trimmed.replace(",", "")
                }
            }
            trimmed.contains('.') -> {
                val parts = trimmed.split('.')
                if (parts.size > 2 || (parts.size == 2 && parts[1].length == 3)) {
                    trimmed.replace(".", "")
                } else {
                    trimmed
                }
            }
            else -> trimmed
        }

        val parsed = normalized.toDoubleOrNull() ?: return null
        if (!parsed.isFinite()) return null
        return parsed
    }

    fun toRawInputString(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            String.format(Locale.US, "%.0f", amount)
        } else {
            String.format(Locale.US, "%.2f", amount).trimEnd('0').trimEnd('.')
        }
    }
}
