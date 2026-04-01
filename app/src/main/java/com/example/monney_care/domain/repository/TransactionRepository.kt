package com.example.monney_care.domain.repository

import com.example.monney_care.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {

    // Lấy tất cả giao dịch
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    // Thêm giao dịch mới
    suspend fun insertTransaction(transaction: TransactionEntity)

    // Xóa giao dịch
    suspend fun deleteTransaction(transaction: TransactionEntity)

    //update giao dich
    suspend fun updateTransaction(transaction: TransactionEntity)

}
