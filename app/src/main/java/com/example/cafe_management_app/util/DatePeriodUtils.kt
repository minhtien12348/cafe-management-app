package com.example.cafe_management_app.util

import java.util.Calendar

enum class ReportPeriod {
    DAY, WEEK, MONTH, YEAR
}

enum class OrderDateFilter {
    TODAY, YESTERDAY, WEEK, MONTH, ALL
}

object DatePeriodUtils {

    fun startOfDayMillis(calendar: Calendar = Calendar.getInstance()): Long {
        return calendar.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun periodRange(period: ReportPeriod, now: Calendar = Calendar.getInstance()): Pair<Long, Long> {
        val end = now.timeInMillis + 1
        val startCal = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        when (period) {
            ReportPeriod.DAY -> Unit
            ReportPeriod.WEEK -> startCal.add(Calendar.DAY_OF_YEAR, -6)
            ReportPeriod.MONTH -> startCal.set(Calendar.DAY_OF_MONTH, 1)
            ReportPeriod.YEAR -> {
                startCal.set(Calendar.DAY_OF_YEAR, 1)
                startCal.set(Calendar.MONTH, Calendar.JANUARY)
            }
        }
        return startCal.timeInMillis to end
    }

    fun orderFilterRange(filter: OrderDateFilter, now: Calendar = Calendar.getInstance()): Pair<Long?, Long?> {
        val end = now.timeInMillis + 1
        val startCal = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return when (filter) {
            OrderDateFilter.TODAY -> startCal.timeInMillis to end
            OrderDateFilter.YESTERDAY -> {
                startCal.add(Calendar.DAY_OF_YEAR, -1)
                val start = startCal.timeInMillis
                startCal.add(Calendar.DAY_OF_YEAR, 1)
                start to startCal.timeInMillis
            }
            OrderDateFilter.WEEK -> {
                startCal.add(Calendar.DAY_OF_YEAR, -6)
                startCal.timeInMillis to end
            }
            OrderDateFilter.MONTH -> {
                startCal.set(Calendar.DAY_OF_MONTH, 1)
                startCal.timeInMillis to end
            }
            OrderDateFilter.ALL -> null to null
        }
    }

    fun periodLabel(period: ReportPeriod): String {
        return when (period) {
            ReportPeriod.DAY -> "Today"
            ReportPeriod.WEEK -> "Last 7 days"
            ReportPeriod.MONTH -> "This month"
            ReportPeriod.YEAR -> "This year"
        }
    }
}
