package com.example.monney_care.presentation.category

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.example.monney_care.data.local.entity.CategoryEntity
import com.example.monney_care.databinding.DialogAddCategoryBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddCategoryDialog : DialogFragment() {

    private var _binding: DialogAddCategoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CategoryViewModel by viewModels()
    private var categoryType: String = "EXPENSE"

    companion object {
        private const val ARG_TYPE = "category_type"

        fun newInstance(type: String): AddCategoryDialog {
            return AddCategoryDialog().apply {
                arguments = Bundle().apply {
                    putString(ARG_TYPE, type)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        categoryType = arguments?.getString(ARG_TYPE) ?: "EXPENSE"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        binding.btnSave.setOnClickListener {
            saveCategory()
        }
    }

    private fun saveCategory() {
        val name = binding.etCategoryName.text.toString().trim()
        val icon = binding.etIcon.text.toString().trim()

        // Validate
        if (name.isEmpty()) {
            Toast.makeText(requireContext(), "Vui lòng nhập tên nhóm phân loại", Toast.LENGTH_SHORT).show()
            return
        }

        // Tạo category mới
        val category = CategoryEntity(
            name = name,
            icon = icon.ifEmpty { "📁" }, // Icon mặc định nếu không nhập
            type = categoryType,
            isDefault = false
        )

        // Lưu vào database
        viewModel.addCategory(category)

        Toast.makeText(requireContext(), "Đã thêm danh mục", Toast.LENGTH_SHORT).show()
        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
