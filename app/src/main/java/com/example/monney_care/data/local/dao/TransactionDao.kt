package com.example.monney_care.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.monney_care.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    // Lấy tất cả giao dịch, sắp xếp theo ngày mới nhất
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    // Thêm giao dịch mới
    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity)

    // Xóa giao dịch
    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    // Lấy giao dịch theo khoảng thời gian (dùng cho thống kê)
    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<TransactionEntity>>

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

}
