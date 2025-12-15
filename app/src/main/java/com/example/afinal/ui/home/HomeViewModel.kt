package com.example.afinal.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.afinal.data.local.ExpenseEntity
import com.example.afinal.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class TimeRange {
    TODAY, YESTERDAY, WEEK, ALL
}

data class HomeUiState(
    val expenseList: List<ExpenseEntity> = emptyList(),
    val totalExpense: Double = 0.0,
    val selectedTimeRange: TimeRange = TimeRange.TODAY
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _timeRange = MutableStateFlow(TimeRange.TODAY)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.getAllExpenses(),
        _timeRange
    ) { list, range ->
        val filteredList = filterExpenses(list, range)
        HomeUiState(
            expenseList = filteredList,
            totalExpense = filteredList.sumOf { it.amount },
            selectedTimeRange = range
        )
    }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun setTimeRange(range: TimeRange) {
        _timeRange.value = range
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    private fun filterExpenses(list: List<ExpenseEntity>, range: TimeRange): List<ExpenseEntity> {
        val calendar = java.util.Calendar.getInstance()
        val todayStart = getStartOfDay(calendar)
        val todayEnd = todayStart + 86400000

        return when (range) {
            TimeRange.TODAY -> list.filter { it.date in todayStart until todayEnd }
            TimeRange.YESTERDAY -> {
                val yesterdayStart = todayStart - 86400000
                list.filter { it.date in yesterdayStart until todayStart }
            }
            TimeRange.WEEK -> {
                val weekStart = todayStart - (6 * 86400000) // Last 7 days including today
                list.filter { it.date >= weekStart }
            }
            TimeRange.ALL -> list
        }
    }

    private fun getStartOfDay(calendar: java.util.Calendar): Long {
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
