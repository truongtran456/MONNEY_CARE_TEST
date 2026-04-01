package com.example.monney_care.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String,
    val type: String,           // "INCOME" hoặc "EXPENSE"
    val isDefault: Boolean = false  // Danh mục mặc định không cho xóa
)
