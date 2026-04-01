package com.example.monney_care.presentation.wallet

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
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
import com.example.monney_care.databinding.FragmentWalletBinding
import com.example.monney_care.presentation.add_transaction.AddTransactionDialog
import com.example.monney_care.presentation.transaction.TransactionAdapter
import com.example.monney_care.presentation.transaction.TransactionListItem
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

@AndroidEntryPoint
class WalletFragment : Fragment() {

    private var _binding: FragmentWalletBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WalletViewModel by viewModels()
    private lateinit var adapter: TransactionAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWalletBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupMonthSelector()
        setupSearchView()
        observeData()
        setupSwipeToDelete()
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter { item ->
            when (item) {
                is TransactionListItem.TransactionItem -> {
                    val dialog = AddTransactionDialog.newInstance(item.transaction)
                    dialog.show(childFragmentManager, "EditTransactionDialog")
                }
                is TransactionListItem.DateHeader -> {}
            }
        }
        binding.recyclerView.adapter = adapter
    }

    private fun setupMonthSelector() {
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)

        // Tạo danh sách 12 tháng gần nhất
        val monthList = mutableListOf<String>()
        val monthDataList = mutableListOf<Pair<Int, Int>>() // (month, year)

        for (i in 0..11) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.MONTH, -i)
            val month = cal.get(Calendar.MONTH)
            val year = cal.get(Calendar.YEAR)
            
            val monthName = when (month) {
                0 -> "Tháng 1"
                1 -> "Tháng 2"
                2 -> "Tháng 3"
                3 -> "Tháng 4"
                4 -> "Tháng 5"
                5 -> "Tháng 6"
                6 -> "Tháng 7"
                7 -> "Tháng 8"
                8 -> "Tháng 9"
                9 -> "Tháng 10"
                10 -> "Tháng 11"
                11 -> "Tháng 12"
                else -> ""
            }
            monthList.add("$monthName, $year")
            monthDataList.add(Pair(month, year))
        }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            monthList
        )
        binding.monthSelector.setAdapter(adapter)
        binding.monthSelector.setText(monthList[0], false)

        binding.monthSelector.setOnItemClickListener { _, _, position, _ ->
            val (month, year) = monthDataList[position]
            viewModel.setMonth(month, year)
        }
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { viewModel.searchTransactions(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                // Real-time search khi user gõ
                viewModel.searchTransactions(newText ?: "")
                return true
            }
        })
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                //qsat va cap nhat lai list khi co thay doi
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
