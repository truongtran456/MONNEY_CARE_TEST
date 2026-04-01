package com.example.monney_care.presentation.transaction

// Data class cho biểu đồ thu chi theo tháng
data class MonthlyData(
    val month: String,      // "Tháng 1", "Tháng 2"...
    val income: Float,      // Tổng thu
    val expense: Float      // Tổng chi
)
