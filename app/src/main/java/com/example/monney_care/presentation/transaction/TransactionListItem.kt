package com.example.monney_care.presentation.transaction

import com.example.monney_care.data.local.entity.TransactionEntity

sealed class TransactionListItem {

    // Header hiển thị ngày + thứ
    data class DateHeader(
        val date: String,
        val dayOfWeek: String
    ) : TransactionListItem()

    // Item giao dịch
    data class TransactionItem(
        val transaction: TransactionEntity
    ) : TransactionListItem()
}
