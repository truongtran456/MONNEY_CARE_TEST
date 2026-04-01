package com.example.monney_care.presentation.category

import com.example.monney_care.data.local.entity.CategoryEntity

sealed class CategoryListItem {
    data class CategoryItem(val category: CategoryEntity) : CategoryListItem()
    object AddButton : CategoryListItem()
}
