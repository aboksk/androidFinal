package com.example.afinal.repository

import com.example.afinal.data.local.ExpenseDao
import com.example.afinal.data.local.ExpenseEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ExpenseRepositoryImpl @Inject constructor(
    private val dao: ExpenseDao
) : ExpenseRepository {

    override fun getAllExpenses(): Flow<List<ExpenseEntity>> {
        return dao.getAllExpenses()
    }

    override suspend fun getExpenseById(id: Int): ExpenseEntity? {
        return dao.getExpenseById(id)
    }

    override suspend fun insertExpense(expense: ExpenseEntity) {
        dao.insertExpense(expense)
    }

    override suspend fun updateExpense(expense: ExpenseEntity) {
        dao.updateExpense(expense)
    }

    override suspend fun deleteExpense(expense: ExpenseEntity) {
        dao.deleteExpense(expense)
    }
}
