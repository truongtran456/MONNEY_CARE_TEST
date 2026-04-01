package com.example.monney_care.presentation.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monney_care.data.local.entity.TransactionEntity
import com.example.monney_care.domain.repository.TransactionRepository
import com.example.monney_care.presentation.transaction.TransactionListItem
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
class WalletViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _transactions = MutableStateFlow<List<TransactionListItem>>(emptyList())
    val transactions: StateFlow<List<TransactionListItem>> = _transactions.asStateFlow()

    private val _totalIncome = MutableStateFlow(0.0)
    val totalIncome: StateFlow<Double> = _totalIncome.asStateFlow()

    private val _totalExpense = MutableStateFlow(0.0)
    val totalExpense: StateFlow<Double> = _totalExpense.asStateFlow()

    private val _totalIncomeFormatted = MutableStateFlow("")
    val totalIncomeFormatted: StateFlow<String> = _totalIncomeFormatted.asStateFlow()

    private val _totalExpenseFormatted = MutableStateFlow("")
    val totalExpenseFormatted: StateFlow<String> = _totalExpenseFormatted.asStateFlow()

    private var selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH)
    private var selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR)

    // StateFlow cho search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadTransactions()
    }

    fun setMonth(month: Int, year: Int) {
        selectedMonth = month
        selectedYear = year
        loadTransactions()
    }

    fun searchTransactions(query: String) {
        _searchQuery.value = query
        loadTransactions()
    }

    // load giao dich tu db , loc theo thang va search
    private fun loadTransactions() {
        viewModelScope.launch {
            repository.getAllTransactions().collect { allTransactions ->
                // Lọc theo tháng
                val filteredByMonth = filterByMonth(allTransactions, selectedMonth, selectedYear)

                // Lọc theo search query
                val filteredTransactions = if (_searchQuery.value.isEmpty()) {
                    filteredByMonth
                } else {
                    filteredByMonth.filter { transaction ->
                        transaction.categoryName.contains(_searchQuery.value, ignoreCase = true) ||
                                transaction.note.contains(_searchQuery.value, ignoreCase = true)
                    }
                }

                calculateTotals(filteredTransactions)
                _transactions.value = groupTransactionsByDate(filteredTransactions)
            }
        }
    }

    private fun filterByMonth(
        transactions: List<TransactionEntity>,
        month: Int,
        year: Int
    ): List<TransactionEntity> {
        val calendar = Calendar.getInstance()
        return transactions.filter { transaction ->
            calendar.timeInMillis = transaction.date
            calendar.get(Calendar.MONTH) == month && calendar.get(Calendar.YEAR) == year
        }
    }

    //tính tổng thu chi
    private fun calculateTotals(transactions: List<TransactionEntity>) {
        var income = 0.0
        var expense = 0.0

        transactions.forEach { transaction ->
            when (transaction.type) {
                "INCOME" -> income += transaction.amount
                "EXPENSE" -> expense += transaction.amount
            }
        }

        _totalIncome.value = income
        _totalExpense.value = expense
        
        _totalIncomeFormatted.value = CurrencyUtils.formatCurrency(income)
        _totalExpenseFormatted.value = CurrencyUtils.formatCurrency(expense)
    }

    //nhóm giao dịch theo ngày để hiển thị
    private fun groupTransactionsByDate(transactions: List<TransactionEntity>): List<TransactionListItem> {
        val result = mutableListOf<TransactionListItem>()
        val groupedMap = transactions.groupBy { transaction ->
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = transaction.date
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            calendar.timeInMillis
        }.toSortedMap(reverseOrder())

        groupedMap.forEach { (dateTimestamp, transactionsForDate) ->
            val (dayOfWeek, date) = DateUtils.formatDate(dateTimestamp)
            result.add(TransactionListItem.DateHeader(
                date = if (date.isEmpty()) dayOfWeek else date,
                dayOfWeek = if (date.isEmpty()) "" else dayOfWeek
            ))
            transactionsForDate.forEach { transaction ->
                result.add(TransactionListItem.TransactionItem(transaction))
            }
        }

        return result
    }

    //xóa giao dịch
    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }
}
