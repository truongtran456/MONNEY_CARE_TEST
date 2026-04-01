package com.example.monney_care.data.repository

import com.example.monney_care.data.local.dao.CategoryDao
import com.example.monney_care.data.local.entity.CategoryEntity
import com.example.monney_care.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao
) : CategoryRepository {
    
    override fun getCategoriesByType(type: String): Flow<List<CategoryEntity>> {
        return dao.getCategoriesByType(type)
    }
    
    override fun getAllCategories(): Flow<List<CategoryEntity>> {
        return dao.getAllCategories()
    }
    
    override suspend fun insertCategory(category: CategoryEntity) {
        dao.insertCategory(category)
    }
    
    override suspend fun updateCategory(category: CategoryEntity) {
        dao.updateCategory(category)
    }
    
    override suspend fun deleteCategory(category: CategoryEntity) {
        dao.deleteCategory(category)
    }
}
