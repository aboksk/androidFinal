package com.example.afinal.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.afinal.data.local.CategoryDao
import com.example.afinal.data.local.ExpenseDao
import com.example.afinal.data.local.ExpenseDatabase
import com.example.afinal.repository.ExpenseRepository
import com.example.afinal.repository.ExpenseRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideExpenseDatabase(@ApplicationContext context: Context): ExpenseDatabase {
        return Room.databaseBuilder(
            context,
            ExpenseDatabase::class.java,
            "expense_database"
        )
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                super.onCreate(db)
                // Pre-populate categories
                // Colors: Red, Blue, Orange, Purple, Green, Cyan, Grey
                val commands = listOf(
                    "INSERT INTO categories (name, color, isDefault) VALUES ('Food', -1739917, 1)",
                    "INSERT INTO categories (name, color, isDefault) VALUES ('Transport', -10177034, 1)",
                    "INSERT INTO categories (name, color, isDefault) VALUES ('Entertainment', -18555, 1)",
                    "INSERT INTO categories (name, color, isDefault) VALUES ('Utilities', -4560696, 1)",
                    "INSERT INTO categories (name, color, isDefault) VALUES ('Shopping', -8271996, 1)",
                    "INSERT INTO categories (name, color, isDefault) VALUES ('Health', -11677471, 1)",
                    "INSERT INTO categories (name, color, isDefault) VALUES ('Other', -4342339, 1)"
                )
                commands.forEach { db.execSQL(it) }
            }
        })
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    @Singleton
    fun provideExpenseDao(database: ExpenseDatabase): ExpenseDao {
        return database.expenseDao()
    }

    @Provides
    @Singleton
    fun provideCategoryDao(database: ExpenseDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    @Singleton
    fun provideExpenseRepository(dao: ExpenseDao): ExpenseRepository {
        return ExpenseRepositoryImpl(dao)
    }
}
