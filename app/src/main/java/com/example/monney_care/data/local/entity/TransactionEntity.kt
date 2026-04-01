package com.example.monney_care.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String,           // "INCOME" hoặc "EXPENSE"
    val categoryName: String,
    val categoryIcon: String = "📁",  // Icon emoji của category
    val amount: Double,
    val date: Long,
    val note: String
)
