package com.example.monney_care.presentation.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monney_care.data.local.entity.TransactionEntity
import com.example.monney_care.domain.repository.TransactionRepository
import com.example.monney_care.utils.Constants
import com.example.monney_care.utils.CurrencyUtils
import com.example.monney_care.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _transactions = MutableStateFlow<List<TransactionListItem>>(emptyList())
    val transactions: StateFlow<List<TransactionListItem>> = _transactions.asStateFlow()

    private val _monthlyExpense = MutableStateFlow(0.0)
    val monthlyExpense: StateFlow<Double> = _monthlyExpense.asStateFlow()

    private val _monthlyIncome = MutableStateFlow(0.0)
    val monthlyIncome: StateFlow<Double> = _monthlyIncome.asStateFlow()

    private val _monthlyExpenseFormatted = MutableStateFlow("")
    val monthlyExpenseFormatted: StateFlow<String> = _monthlyExpenseFormatted.asStateFlow()

    private val _budgetRemaining = MutableStateFlow("")
    val budgetRemaining: StateFlow<String> = _budgetRemaining.asStateFlow()

    // Data cho chart (6 tháng gần nhất)
    private val _chartData = MutableStateFlow<List<MonthlyData>>(emptyList())
    val chartData: StateFlow<List<MonthlyData>> = _chartData.asStateFlow()

    init {
        loadTransactions()
    }

    private fun loadTransactions() {
        viewModelScope.launch {
            repository.getAllTransactions().collect { transactionList ->
                _transactions.value = groupTransactionsByDate(transactionList)
                calculateMonthlyTotals(transactionList)
                calculateChartData(transactionList)
            }
        }
    }

    private fun calculateMonthlyTotals(transactions: List<TransactionEntity>) {
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)

        var expense = 0.0
        var income = 0.0

        transactions.forEach { transaction ->
            calendar.timeInMillis = transaction.date
            if (calendar.get(Calendar.MONTH) == currentMonth && calendar.get(Calendar.YEAR) == currentYear) {
                when (transaction.type) {
                    Constants.TRANSACTION_TYPE_EXPENSE -> expense += transaction.amount
                    Constants.TRANSACTION_TYPE_INCOME -> income += transaction.amount
                }
            }
        }

        _monthlyExpense.value = expense
        _monthlyIncome.value = income
        
        // Format sẵn để XML dùng
        _monthlyExpenseFormatted.value = CurrencyUtils.formatCurrency(expense).replace(" đ", "")
        _budgetRemaining.value = "Số dư: ${CurrencyUtils.formatCurrency(income - expense)}"
    }

    // Gom nhóm giao dịch theo ngày để hiển thị trong RecyclerView
    private fun groupTransactionsByDate(transactions: List<TransactionEntity>): List<TransactionListItem> {
        val result = mutableListOf<TransactionListItem>()

        val grouped = transactions.groupBy { transaction ->
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = transaction.date
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            calendar.timeInMillis
        }

        grouped.toSortedMap(reverseOrder()).forEach { (dateTimestamp, transactionsInDay) ->
            val (dayOfWeek, date) = DateUtils.formatDate(dateTimestamp)
            result.add(
                TransactionListItem.DateHeader(
                    date = if (date.isEmpty()) dayOfWeek else date,
                    dayOfWeek = if (date.isEmpty()) "" else dayOfWeek
                )
            )

            transactionsInDay.forEach { transaction ->
                result.add(TransactionListItem.TransactionItem(transaction))
            }
        }
        return result
    }

    // Tính dữ liệu cho biểu đồ (6 tháng gần nhat)
    private fun calculateChartData(transactions: List<TransactionEntity>) {
        val calendar = Calendar.getInstance()
        val monthlyDataList = mutableListOf<MonthlyData>()

        // Lấy 6 tháng gần nhất
        for (i in 5 downTo 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.MONTH, -i)
            val month = cal.get(Calendar.MONTH)
            val year = cal.get(Calendar.YEAR)

            var income = 0f
            var expense = 0f

            transactions.forEach { transaction ->
                calendar.timeInMillis = transaction.date
                if (calendar.get(Calendar.MONTH) == month && 
                    calendar.get(Calendar.YEAR) == year) {
                    when (transaction.type) {
                        Constants.TRANSACTION_TYPE_INCOME -> income += transaction.amount.toFloat()
                        Constants.TRANSACTION_TYPE_EXPENSE -> expense += transaction.amount.toFloat()
                    }
                }
            }

            monthlyDataList.add(MonthlyData(DateUtils.getMonthName(month), income, expense))
        }

        _chartData.value = monthlyDataList
    }

    fun addTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.insertTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }
}
