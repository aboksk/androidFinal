package com.example.afinal.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.afinal.data.local.ExpenseEntity
import com.example.afinal.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

data class StatsUiState(
    val totalToday: Double = 0.0,
    val totalMonth: Double = 0.0,
    val weeklyData: List<Pair<String, Double>> = emptyList(), // Day Name -> Amount
    val categoryData: List<Pair<String, Double>> = emptyList() // Category -> Amount
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    repository: ExpenseRepository
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = repository.getAllExpenses()
        .map { expenses ->
            calculateStats(expenses)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState()
        )

    private fun calculateStats(expenses: List<ExpenseEntity>): StatsUiState {
        val calendar = Calendar.getInstance()
        
        // Today
        val todayStart = getStartOfDay(calendar)
        val todayEnd = todayStart + 86400000 // approx
        val totalToday = expenses.filter { it.date in todayStart..todayEnd }.sumOf { it.amount }

        // This Month
        val monthStart = getStartOfMonth(calendar.clone() as Calendar)
        val totalMonth = expenses.filter { it.date >= monthStart }.sumOf { it.amount }

        // Chart Data: Last 7 days
        val weeklyData = mutableListOf<Pair<String, Double>>()
        val chartCalendar = Calendar.getInstance()
        chartCalendar.add(Calendar.DAY_OF_YEAR, -6) // 7 days ago

        val dayFormatter = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())

        for (i in 0..6) {
            val start = getStartOfDay(chartCalendar)
            val end = start + 86400000
            val daySum = expenses.filter { it.date in start until end }.sumOf { it.amount }
            val dayName = dayFormatter.format(chartCalendar.time)
            weeklyData.add(dayName to daySum)
            chartCalendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        // Category Data
        val categoryData = expenses.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }

        return StatsUiState(
            totalToday = totalToday,
            totalMonth = totalMonth,
            weeklyData = weeklyData,
            categoryData = categoryData
        )
    }

    private fun getStartOfDay(calendar: Calendar): Long {
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getStartOfMonth(calendar: Calendar): Long {
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        return getStartOfDay(calendar)
    }
}
