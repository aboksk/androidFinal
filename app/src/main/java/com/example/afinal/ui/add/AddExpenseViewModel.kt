package com.example.afinal.ui.add

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.afinal.data.local.ExpenseEntity
import com.example.afinal.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    categoryRepository: com.example.afinal.repository.CategoryRepository,
    savedStateHandle: androidx.lifecycle.SavedStateHandle
) : ViewModel() {

    private val expenseId: Int = savedStateHandle["expenseId"] ?: -1
    private var isEditMode = expenseId != -1

    var title by mutableStateOf("")
    var amount by mutableStateOf("")
    var category by mutableStateOf("") 
    var date by mutableLongStateOf(System.currentTimeMillis())
    
    // UI Validation state
    var isAmountError by mutableStateOf(false)

    val categories = categoryRepository.categories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        if (isEditMode) {
            viewModelScope.launch {
                val expense = repository.getExpenseById(expenseId)
                if (expense != null) {
                    title = expense.title
                    amount = expense.amount.toString()
                    category = expense.category
                    date = expense.date
                }
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        title = newTitle
    }

    fun onAmountChange(newAmount: String) {
        amount = newAmount
        isAmountError = false
    }

    fun onCategoryChange(newCategory: String) {
        category = newCategory
    }

    fun onDateChange(newDate: Long) {
        date = newDate
    }

    fun saveExpense(onSuccess: () -> Unit) {
        val amountDouble = amount.toDoubleOrNull()
        if (title.isBlank() || amountDouble == null || amountDouble <= 0) {
            isAmountError = true
            return
        }

        viewModelScope.launch {
            val expense = ExpenseEntity(
                id = if (isEditMode) expenseId else 0,
                title = title.trim(),
                amount = amountDouble,
                category = category,
                date = date
            )
            if (isEditMode) {
                repository.updateExpense(expense)
            } else {
                repository.insertExpense(expense)
            }
            onSuccess()
        }
    }
}
