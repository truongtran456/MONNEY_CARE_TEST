package com.example.monney_care.presentation.add_transaction

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.monney_care.R
import com.example.monney_care.data.local.entity.TransactionEntity
import com.example.monney_care.databinding.DialogAddTransactionBinding
import com.example.monney_care.presentation.category.CategoryViewModel
import com.example.monney_care.presentation.transaction.TransactionViewModel
import com.example.monney_care.utils.DateUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@AndroidEntryPoint
class AddTransactionDialog : DialogFragment() {

    private var _binding: DialogAddTransactionBinding? = null
    private val binding get() = _binding!!
    private val transactionViewModel: TransactionViewModel by viewModels()
    private val categoryViewModel: CategoryViewModel by viewModels()
    private var selectedDateTimestamp: Long = System.currentTimeMillis()
    private var editingTransaction : TransactionEntity?= null
    private var currentType = "EXPENSE" //Mac dinh la chi

    companion object {
        private const val ARG_TRANSACTION = "transaction"

        fun newInstance(transaction: TransactionEntity? = null): AddTransactionDialog {
            return AddTransactionDialog().apply {
                arguments = Bundle().apply {
                    transaction?.let {
                        putLong("id", it.id)
                        putString("type", it.type)
                        putString("category", it.categoryName)
                        putDouble("amount", it.amount)
                        putLong("date", it.date)
                        putString("note", it.note)
                    }
                }
            }
        }
    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogAddTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDefaultDate()
        setupClickListeners()
        setupCategoryDropdown()
        loadTransactionData()
    }

    private fun setupDefaultDate() {
        // Hiển thị ngày hôm nay mặc định
        updateDateDisplay(selectedDateTimestamp)
    }

    private fun setupCategoryDropdown() {
        // Observe categories và update dropdown khi có thay đổi
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    categoryViewModel.expenseCategories.collect { categories ->
                        if (currentType == "EXPENSE") {
                            val categoryNames = categories.map { "${it.icon} ${it.name}" }
                            val adapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_dropdown_item_1line,
                                categoryNames
                            )
                            binding.etCategory.setAdapter(adapter)
                        }
                    }
                }

                launch {
                    categoryViewModel.incomeCategories.collect { categories ->
                        if (currentType == "INCOME") {
                            val categoryNames = categories.map { "${it.icon} ${it.name}" }
                            val adapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_dropdown_item_1line,
                                categoryNames
                            )
                            binding.etCategory.setAdapter(adapter)
                        }
                    }
                }
            }
        }
    }

    private fun updateCategoryDropdown() {
        binding.etCategory.setText("", false)
        
        val categories = if (currentType == "EXPENSE") {
            categoryViewModel.expenseCategories.value
        } else {
            categoryViewModel.incomeCategories.value
        }
        
        val categoryNames = categories.map { "${it.icon} ${it.name}" }
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            categoryNames
        )
        binding.etCategory.setAdapter(adapter)
    }

    private fun setupClickListeners() {
        // Khi đổi loại giao dịch (Thu/Chi), cập nhật danh mục
        binding.toggleType.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                currentType = when (checkedId) {
                    R.id.btnIncome -> "INCOME"
                    else -> "EXPENSE"
                }
                updateCategoryDropdown()
            }
        }
        
        // chọn ngày
        binding.etDate.setOnClickListener {
            showDatePicker()
        }
        // Nút Hủy
        binding.btnCancel.setOnClickListener {
            dismiss()
        }
        // Nút Lưu
        binding.btnSave.setOnClickListener {
            saveTransaction()
        }
    }

    // load data len form neu la edit
    private fun loadTransactionData() {
        arguments?.let { args ->
            if (args.containsKey("id")) {
                // Đang edit
                editingTransaction = TransactionEntity(
                    id = args.getLong("id"),
                    type = args.getString("type") ?: "EXPENSE",
                    categoryName = args.getString("category") ?: "",
                    amount = args.getDouble("amount"),
                    date = args.getLong("date"),
                    note = args.getString("note") ?: ""
                )

                // Fill data vào form
                binding.etAmount.setText(editingTransaction!!.amount.toString())
                binding.etCategory.setText(editingTransaction!!.categoryName)
                binding.etNote.setText(editingTransaction!!.note)

                if (editingTransaction!!.type == "INCOME") {
                    binding.toggleType.check(R.id.btnIncome)
                } else {
                    binding.toggleType.check(R.id.btnExpense)
                }

                // Đổi title
                // binding.tvTitle.text = "Sửa giao dịch"  // Nếu có TextView title
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = selectedDateTimestamp

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                // User chọn ngày
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(year, month, dayOfMonth)
                selectedDateTimestamp = selectedCalendar.timeInMillis

                // Cập nhật hiển thị
                updateDateDisplay(selectedDateTimestamp)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePickerDialog.show()
    }

    private fun updateDateDisplay(timestamp: Long) {
        binding.etDate.setText(DateUtils.formatDateSimple(timestamp))
    }

    private fun saveTransaction() {
        // Lấy dữ liệu từ form
        val amountText = binding.etAmount.text.toString()
        val categoryWithIcon = binding.etCategory.text.toString()
        val note = binding.etNote.text.toString()

        // Validate
        if (amountText.isEmpty()) {
            Toast.makeText(context, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show()
            return
        }
        if (categoryWithIcon.isEmpty()) {
            Toast.makeText(context, "Vui lòng chọn danh mục", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Tách icon và tên danh mục
        val icon = categoryWithIcon.substringBefore(" ").trim()
        val category = categoryWithIcon.substringAfter(" ").trim()
        
        // Lấy loại giao dịch (Thu hay Chi)
        val type = when (binding.toggleType.checkedButtonId) {
            R.id.btnIncome -> "INCOME"
            else -> "EXPENSE"
        }

        if (editingTransaction != null) {
            // CẬP NHẬT giao dịch cũ
            val updatedTransaction = editingTransaction!!.copy(
                type = type,
                categoryName = category,
                categoryIcon = icon,
                amount = amountText.toDouble(),
                date = selectedDateTimestamp,
                note = note
            )
            transactionViewModel.updateTransaction(updatedTransaction)
            Toast.makeText(context, "Đã cập nhật giao dịch", Toast.LENGTH_SHORT).show()
        } else {
            // THÊM MỚI giao dịch
            val transaction = TransactionEntity(
                type = type,
                categoryName = category,
                categoryIcon = icon,
                amount = amountText.toDouble(),
                date = selectedDateTimestamp,
                note = note
            )
            transactionViewModel.addTransaction(transaction)
            Toast.makeText(context, "Đã thêm giao dịch", Toast.LENGTH_SHORT).show()
        }

        dismiss()
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
