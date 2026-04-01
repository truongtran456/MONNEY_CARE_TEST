package com.example.monney_care.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.monney_care.data.local.dao.CategoryDao
import com.example.monney_care.data.local.dao.TransactionDao
import com.example.monney_care.data.local.entity.CategoryEntity
import com.example.monney_care.data.local.entity.TransactionEntity

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
}
