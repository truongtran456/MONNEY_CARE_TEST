package com.example.monney_care.presentation.transaction

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.monney_care.R
import com.example.monney_care.data.local.entity.TransactionEntity
import com.example.monney_care.databinding.FragmentTransactionBinding
import com.example.monney_care.presentation.add_transaction.AddTransactionDialog
import com.example.monney_care.utils.DateUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.Calendar

@AndroidEntryPoint
class TransactionFragment : Fragment() {

    private var _binding: FragmentTransactionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TransactionViewModel by viewModels()
    private lateinit var adapter: TransactionAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTransactionBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupChart()
        observeTransactions()
        observeChartData()
        setupSwipeToDelete()
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter { transactionEntity -> 
            showEditDialog(transactionEntity)
        }
        binding.recyclerView.adapter = adapter
    }

    private fun showEditDialog(transaction: TransactionEntity) {
        val dialog = AddTransactionDialog.newInstance(transaction)
        dialog.show(childFragmentManager, "EditTransactionDialog")
    }

    private fun observeTransactions() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.transactions.collect { transactions ->
                    adapter.submitList(transactions)
                }
            }
        }
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val item = adapter.currentList[position]

                // Chỉ cho phép xóa TransactionItem, không xóa DateHeader
                if (item is TransactionListItem.TransactionItem) {
                    showDeleteConfirmationDialog(item.transaction, position)
                } else {
                    // Nếu là header, restore lại item
                    adapter.notifyItemChanged(position)
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                val position = viewHolder.adapterPosition
                
                // Kiểm tra position hợp lệ
                if (position < 0 || position >= adapter.currentList.size) {
                    super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                    return
                }
                
                val item = adapter.currentList[position]

                // Chỉ vẽ background đỏ cho TransactionItem
                if (item is TransactionListItem.TransactionItem) {
                    val paint = Paint().apply {
                        color = ContextCompat.getColor(requireContext(), R.color.accent)
                    }

                    val background = RectF(
                        itemView.right.toFloat() + dX,
                        itemView.top.toFloat(),
                        itemView.right.toFloat(),
                        itemView.bottom.toFloat()
                    )
                    c.drawRect(background, paint)

                    // Vẽ icon thùng rác
                    val deleteIcon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_delete)
                    deleteIcon?.let { icon ->
                        val iconMargin = (itemView.height - icon.intrinsicHeight) / 2
                        val iconTop = itemView.top + iconMargin
                        val iconBottom = iconTop + icon.intrinsicHeight
                        val iconLeft = itemView.right - iconMargin - icon.intrinsicWidth
                        val iconRight = itemView.right - iconMargin

                        icon.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                        icon.draw(c)
                    }
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }

            override fun getSwipeThreshold(viewHolder: RecyclerView.ViewHolder): Float {
                return 0.3f // Chỉ cần swipe 30% là trigger
            }
        })

        itemTouchHelper.attachToRecyclerView(binding.recyclerView)
    }

    private fun showDeleteConfirmationDialog(transaction: TransactionEntity, position: Int) {
        AlertDialog.Builder(requireContext())
            .setTitle("Xóa giao dịch")
            .setMessage("Bạn có chắc chắn muốn xóa giao dịch này không?")
            .setPositiveButton("Xóa") { _, _ ->
                viewModel.deleteTransaction(transaction)
            }
            .setNegativeButton("Hủy") { _, _ ->
                // Restore lại item nếu hủy
                adapter.notifyItemChanged(position)
            }
            .setOnCancelListener {
                // Restore lại item nếu dismiss dialog
                adapter.notifyItemChanged(position)
            }
            .show()
    }

    //cau hình biểu đồ
    private fun setupChart() {
        binding.lineChart.apply {
            description.isEnabled = false
            
            setDrawGridBackground(false)
            
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            
            legend.isEnabled = false
            
            // Setup trục X (tháng)
            xAxis.apply {
                position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
                textColor = android.graphics.Color.WHITE
                setDrawGridLines(false)
                granularity = 1f
            }
            
            // Setup trục Y bên trái
            axisLeft.apply {
                textColor = android.graphics.Color.WHITE
                setDrawGridLines(true)
                gridColor = android.graphics.Color.parseColor("#40FFFFFF")
            }
            
            // Tắt trục Y bên phải
            axisRight.isEnabled = false
            
            // Enable touch gestures
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(false)
            setPinchZoom(false)
        }
    }

    private fun observeChartData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.chartData.collect { monthlyDataList ->
                    updateChart(monthlyDataList)
                }
            }
        }
    }

    // vẽ 2 đường line (hồng và xanh) với cubic bezier (đường cong mượt)
    private fun updateChart(monthlyDataList: List<MonthlyData>) {
        if (monthlyDataList.isEmpty()) return

        // Tạo entries cho đường Thu nhập (hồng)
        val incomeEntries = monthlyDataList.mapIndexed { index, data ->
            com.github.mikephil.charting.data.Entry(index.toFloat(), data.income)
        }

        // Tạo entries cho đường Chi tiêu (xanh)
        val expenseEntries = monthlyDataList.mapIndexed { index, data ->
            com.github.mikephil.charting.data.Entry(index.toFloat(), data.expense)
        }

        // Dataset cho Thu nhập
        val incomeDataSet = com.github.mikephil.charting.data.LineDataSet(incomeEntries, "Thu nhập").apply {
            color = android.graphics.Color.parseColor("#E91E63") // Hồng
            setCircleColor(android.graphics.Color.parseColor("#E91E63"))
            lineWidth = 2f
            circleRadius = 4f
            setDrawValues(false)
            mode = com.github.mikephil.charting.data.LineDataSet.Mode.CUBIC_BEZIER // Đường cong mượt
        }

        // Dataset cho Chi tiêu
        val expenseDataSet = com.github.mikephil.charting.data.LineDataSet(expenseEntries, "Chi tiêu").apply {
            color = android.graphics.Color.parseColor("#4CAF50") // Xanh
            setCircleColor(android.graphics.Color.parseColor("#4CAF50"))
            lineWidth = 2f
            circleRadius = 4f
            setDrawValues(false)
            mode = com.github.mikephil.charting.data.LineDataSet.Mode.CUBIC_BEZIER
        }

        // Tạo LineData và set vào chart
        val lineData = com.github.mikephil.charting.data.LineData(incomeDataSet, expenseDataSet)
        binding.lineChart.data = lineData

        // Setup labels cho trục X (tên tháng)
        binding.lineChart.xAxis.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index >= 0 && index < monthlyDataList.size) {
                    monthlyDataList[index].month
                } else ""
            }
        }

        // Refresh chart
        binding.lineChart.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
