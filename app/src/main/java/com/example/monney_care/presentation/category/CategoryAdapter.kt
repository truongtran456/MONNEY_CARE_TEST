package com.example.monney_care.presentation.category

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.monney_care.databinding.ItemCategoryAddBinding
import com.example.monney_care.databinding.ItemCategoryBinding

class CategoryAdapter(
    private val onCategoryClick: (CategoryListItem) -> Unit
) : ListAdapter<CategoryListItem, RecyclerView.ViewHolder>(DiffCallback()) {

    companion object {
        private const val VIEW_TYPE_CATEGORY = 0
        private const val VIEW_TYPE_ADD = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is CategoryListItem.CategoryItem -> VIEW_TYPE_CATEGORY
            is CategoryListItem.AddButton -> VIEW_TYPE_ADD
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_ADD -> {
                val binding = ItemCategoryAddBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                AddButtonViewHolder(binding, onCategoryClick)
            }
            else -> {
                val binding = ItemCategoryBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                CategoryViewHolder(binding, onCategoryClick)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is CategoryListItem.CategoryItem -> (holder as CategoryViewHolder).bind(item.category)
            is CategoryListItem.AddButton -> {}
        }
    }

    class CategoryViewHolder(
        private val binding: ItemCategoryBinding,
        private val onCategoryClick: (CategoryListItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(category: com.example.monney_care.data.local.entity.CategoryEntity) {
            binding.tvIcon.text = category.icon
            binding.tvName.text = category.name

            binding.root.setOnClickListener {
                onCategoryClick(CategoryListItem.CategoryItem(category))
            }
        }
    }

    class AddButtonViewHolder(
        private val binding: ItemCategoryAddBinding,
        private val onCategoryClick: (CategoryListItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                onCategoryClick(CategoryListItem.AddButton)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<CategoryListItem>() {
        override fun areItemsTheSame(oldItem: CategoryListItem, newItem: CategoryListItem): Boolean {
            return when {
                oldItem is CategoryListItem.CategoryItem && newItem is CategoryListItem.CategoryItem ->
                    oldItem.category.id == newItem.category.id
                oldItem is CategoryListItem.AddButton && newItem is CategoryListItem.AddButton -> true
                else -> false
            }
        }

        override fun areContentsTheSame(oldItem: CategoryListItem, newItem: CategoryListItem): Boolean {
            return oldItem == newItem
        }
    }
}
