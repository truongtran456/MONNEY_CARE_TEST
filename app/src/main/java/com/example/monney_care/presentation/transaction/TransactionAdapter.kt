package com.example.monney_care.presentation.transaction

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.monney_care.data.local.entity.TransactionEntity
import com.example.monney_care.databinding.ItemDateHeaderBinding
import com.example.monney_care.databinding.ItemTransactionBinding
import com.example.monney_care.utils.CurrencyUtils
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter(
    private val onStransactionClick :(TransactionEntity)-> Unit
) : ListAdapter<TransactionListItem, RecyclerView.ViewHolder>(DiffCallback()) {

    companion object {
        private const val VIEW_TYPE_HEADER = 0
        private const val VIEW_TYPE_TRANSACTION = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is TransactionListItem.DateHeader -> VIEW_TYPE_HEADER
            is TransactionListItem.TransactionItem -> VIEW_TYPE_TRANSACTION
        }
    }

    // ViewHolder cho DateHeader
    class DateHeaderViewHolder(
        private val binding: ItemDateHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(header: TransactionListItem.DateHeader) {
            binding.tvDate.text = header.date
            binding.tvDayOfWeek.text = header.dayOfWeek
        }
    }

    // ViewHolder cho Transaction
    class TransactionViewHolder(
        private val binding: ItemTransactionBinding,
        private val onStransactionClick: (TransactionEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(transaction: com.example.monney_care.data.local.entity.TransactionEntity) {
            // Hiển thị icon từ transaction
            binding.tvCategoryIcon.text = transaction.categoryIcon
            
            binding.tvCategory.text = transaction.categoryName
            binding.tvNote.text = if (transaction.note.isNotEmpty()) transaction.note else "Không có ghi chú"

            val formattedAmount = CurrencyUtils.formatCurrency(transaction.amount)

            if (transaction.type == "INCOME") {
                binding.tvAmount.text = "+$formattedAmount đ"
                binding.tvAmount.setTextColor(Color.parseColor("#4CAF50"))
            } else {
                binding.tvAmount.text = "-$formattedAmount đ"
                binding.tvAmount.setTextColor(Color.parseColor("#F44336"))
            }

            binding.root.setOnClickListener {
                onStransactionClick(transaction)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_HEADER -> {
                val binding = ItemDateHeaderBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                DateHeaderViewHolder(binding)
            }
            else -> {
                val binding = ItemTransactionBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                TransactionViewHolder(binding, onStransactionClick)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is TransactionListItem.DateHeader -> (holder as DateHeaderViewHolder).bind(item)
            is TransactionListItem.TransactionItem -> (holder as TransactionViewHolder).bind(item.transaction)
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<TransactionListItem>() {
        override fun areItemsTheSame(oldItem: TransactionListItem, newItem: TransactionListItem): Boolean {
            return when {
                oldItem is TransactionListItem.DateHeader && newItem is TransactionListItem.DateHeader ->
                    oldItem.date == newItem.date
                oldItem is TransactionListItem.TransactionItem && newItem is TransactionListItem.TransactionItem ->
                    oldItem.transaction.id == newItem.transaction.id
                else -> false
            }
        }

        override fun areContentsTheSame(oldItem: TransactionListItem, newItem: TransactionListItem): Boolean {
            return oldItem == newItem
        }
    }
}
