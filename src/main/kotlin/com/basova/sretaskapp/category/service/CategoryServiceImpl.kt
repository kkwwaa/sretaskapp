package com.basova.sretaskapp.category.service

import com.basova.sretaskapp.category.dto.CategoryResponse
import com.basova.sretaskapp.category.dto.CreateCategoryRequest
import com.basova.sretaskapp.category.dto.UpdateCategoryRequest
import com.basova.sretaskapp.category.entity.Category
import com.basova.sretaskapp.category.mapper.CategoryMapper
import com.basova.sretaskapp.category.repository.CategoryRepository
import com.basova.sretaskapp.common.exception.CategoryNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CategoryServiceImpl(
    private val categoryRepository: CategoryRepository
) : CategoryService {

    @Transactional
    override fun create(request: CreateCategoryRequest): CategoryResponse {
        val category = Category(
            name = request.name.trim()
        )

        val savedCategory = categoryRepository.save(category)

        return CategoryMapper.toResponse(savedCategory)
    }

    @Transactional(readOnly = true)
    override fun findById(id: Long): CategoryResponse {
        val category = findCategoryById(id)

        return CategoryMapper.toResponse(category)
    }

    @Transactional(readOnly = true)
    override fun findAll(): List<CategoryResponse> {
        return categoryRepository.findAll()
            .map { CategoryMapper.toResponse(it) }
    }

    @Transactional
    override fun update(
        id: Long,
        request: UpdateCategoryRequest
    ): CategoryResponse {
        val category = findCategoryById(id)

        category.name = request.name.trim()

        return CategoryMapper.toResponse(category)
    }

    @Transactional
    override fun delete(id: Long) {
        val category = findCategoryById(id)

        categoryRepository.delete(category)
    }

    private fun findCategoryById(id: Long): Category {
        return categoryRepository.findById(id)
            .orElseThrow {
                CategoryNotFoundException(id)
            }
    }
}