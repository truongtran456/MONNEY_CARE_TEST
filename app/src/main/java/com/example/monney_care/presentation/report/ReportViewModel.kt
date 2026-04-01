package com.example.monney_care.presentation.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monney_care.data.local.entity.TransactionEntity
import com.example.monney_care.domain.repository.TransactionRepository
import com.example.monney_care.presentation.transaction.MonthlyData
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
class ReportViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _totalIncome = MutableStateFlow("")
    val totalIncome: StateFlow<String> = _totalIncome.asStateFlow()

    private val _totalExpense = MutableStateFlow("")
    val totalExpense: StateFlow<String> = _totalExpense.asStateFlow()

    private val _balance = MutableStateFlow("")
    val balance: StateFlow<String> = _balance.asStateFlow()

    private val _chartData = MutableStateFlow<List<MonthlyData>>(emptyList())
    val chartData: StateFlow<List<MonthlyData>> = _chartData.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getAllTransactions().collect { transactions ->
                calculateCurrentMonthTotals(transactions)
                calculateChartData(transactions)
            }
        }
    }

    private fun calculateCurrentMonthTotals(transactions: List<TransactionEntity>) {
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)

        var income = 0.0
        var expense = 0.0

        transactions.forEach { transaction ->
            calendar.timeInMillis = transaction.date
            if (calendar.get(Calendar.MONTH) == currentMonth &&
                calendar.get(Calendar.YEAR) == currentYear) {
                when (transaction.type) {
                    "INCOME" -> income += transaction.amount
                    "EXPENSE" -> expense += transaction.amount
                }
            }
        }

        val formatter = java.text.NumberFormat.getInstance(java.util.Locale("vi", "VN"))
        _totalIncome.value = "${formatter.format(income)} đ"
        _totalExpense.value = "${formatter.format(expense)} đ"
        _balance.value = "${formatter.format(income - expense)} đ"
    }

    private fun calculateChartData(transactions: List<TransactionEntity>) {
        val calendar = Calendar.getInstance()
        val monthlyDataList = mutableListOf<MonthlyData>()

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
                        "INCOME" -> income += transaction.amount.toFloat()
                        "EXPENSE" -> expense += transaction.amount.toFloat()
                    }
                }
            }

            val monthName = when (month) {
                0 -> "T1"
                1 -> "T2"
                2 -> "T3"
                3 -> "T4"
                4 -> "T5"
                5 -> "T6"
                6 -> "T7"
                7 -> "T8"
                8 -> "T9"
                9 -> "T10"
                10 -> "T11"
                11 -> "T12"
                else -> ""
            }

            monthlyDataList.add(MonthlyData(monthName, income, expense))
        }

        _chartData.value = monthlyDataList
    }
}
