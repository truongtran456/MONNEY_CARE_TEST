package com.example.monney_care.presentation.category

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.monney_care.databinding.FragmentCategoryBinding
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CategoryViewModel by viewModels()
    private lateinit var adapter: CategoryAdapter

    private var currentType = "EXPENSE"  // Mặc định tab Chi tiêu

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupTabLayout()
        observeCategories()
    }

    private fun setupRecyclerView() {
        adapter = CategoryAdapter { item ->
            when (item) {
                is CategoryListItem.AddButton -> showAddCategoryDialog()
                is CategoryListItem.CategoryItem -> {
                    // TODO: Edit category
                }
            }
        }
        binding.recyclerView.adapter = adapter
    }

    private fun setupTabLayout() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentType = if (tab?.position == 0) "EXPENSE" else "INCOME"
                updateCategoryList()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }
    
    private fun showAddCategoryDialog() {
        val dialog = AddCategoryDialog.newInstance(currentType)
        dialog.show(childFragmentManager, "AddCategoryDialog")
    }

    private fun observeCategories() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.expenseCategories.collect { categories ->
                        if (currentType == "EXPENSE") {
                            val listWithAddButton = categories.map { CategoryListItem.CategoryItem(it) } + CategoryListItem.AddButton
                            adapter.submitList(listWithAddButton)
                        }
                    }
                }

                launch {
                    viewModel.incomeCategories.collect { categories ->
                        if (currentType == "INCOME") {
                            val listWithAddButton = categories.map { CategoryListItem.CategoryItem(it) } + CategoryListItem.AddButton
                            adapter.submitList(listWithAddButton)
                        }
                    }
                }
            }
        }
    }

    private fun updateCategoryList() {
        val categories = if (currentType == "EXPENSE") {
            viewModel.expenseCategories.value
        } else {
            viewModel.incomeCategories.value
        }
        
        // Thêm nút + vào cuối list
        val listWithAddButton = categories.map { CategoryListItem.CategoryItem(it) } + CategoryListItem.AddButton
        adapter.submitList(listWithAddButton)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
