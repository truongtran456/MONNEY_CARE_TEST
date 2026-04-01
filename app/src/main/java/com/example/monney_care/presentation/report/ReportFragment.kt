package com.example.monney_care.presentation.report

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.monney_care.databinding.FragmentReportBinding
import com.example.monney_care.presentation.transaction.MonthlyData
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ReportFragment : Fragment() {

    private var _binding: FragmentReportBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReportViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupChart()
        observeData()
    }

    private fun setupChart() {
        binding.lineChart.apply {
            description.isEnabled = false
            setDrawGridBackground(false)
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            legend.isEnabled = false

            xAxis.apply {
                position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
                textColor = android.graphics.Color.WHITE
                setDrawGridLines(false)
                granularity = 1f
            }

            axisLeft.apply {
                textColor = android.graphics.Color.WHITE
                setDrawGridLines(true)
                gridColor = android.graphics.Color.parseColor("#40FFFFFF")
            }

            axisRight.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(false)
            setPinchZoom(false)
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.totalIncome.collect { income ->
                        binding.tvTotalIncome.text = income
                    }
                }

                launch {
                    viewModel.totalExpense.collect { expense ->
                        binding.tvTotalExpense.text = expense
                    }
                }

                launch {
                    viewModel.balance.collect { balance ->
                        binding.tvBalance.text = balance
                    }
                }

                launch {
                    viewModel.chartData.collect { data ->
                        updateChart(data)
                    }
                }
            }
        }
    }

    private fun updateChart(monthlyDataList: List<MonthlyData>) {
        if (monthlyDataList.isEmpty()) return

        val incomeEntries = monthlyDataList.mapIndexed { index, data ->
            com.github.mikephil.charting.data.Entry(index.toFloat(), data.income)
        }

        val expenseEntries = monthlyDataList.mapIndexed { index, data ->
            com.github.mikephil.charting.data.Entry(index.toFloat(), data.expense)
        }

        val incomeDataSet = com.github.mikephil.charting.data.LineDataSet(incomeEntries, "Thu nhập").apply {
            color = android.graphics.Color.parseColor("#F44336")
            setCircleColor(android.graphics.Color.parseColor("#F44336"))
            lineWidth = 3f
            circleRadius = 5f
            setDrawValues(false)
            mode = com.github.mikephil.charting.data.LineDataSet.Mode.CUBIC_BEZIER
        }

        val expenseDataSet = com.github.mikephil.charting.data.LineDataSet(expenseEntries, "Chi tiêu").apply {
            color = android.graphics.Color.parseColor("#4CAF50")
            setCircleColor(android.graphics.Color.parseColor("#4CAF50"))
            lineWidth = 3f
            circleRadius = 5f
            setDrawValues(false)
            mode = com.github.mikephil.charting.data.LineDataSet.Mode.CUBIC_BEZIER
        }

        val lineData = com.github.mikephil.charting.data.LineData(incomeDataSet, expenseDataSet)
        binding.lineChart.data = lineData

        binding.lineChart.xAxis.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index >= 0 && index < monthlyDataList.size) {
                    monthlyDataList[index].month
                } else ""
            }
        }

        binding.lineChart.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
