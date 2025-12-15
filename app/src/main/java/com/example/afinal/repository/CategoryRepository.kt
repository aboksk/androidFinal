package com.example.afinal.repository

import com.example.afinal.data.local.CategoryDao
import com.example.afinal.data.local.CategoryEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao
) {
    val categories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()

    suspend fun insertCategory(category: CategoryEntity) {
        categoryDao.insertCategory(category)
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        // Prevent deleting if it's default? Logic can be here or UI.
        categoryDao.deleteCategory(category)
    }
}
