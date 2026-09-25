package com.basova.sretaskapp.category.service

import com.basova.sretaskapp.category.dto.CategoryResponse
import com.basova.sretaskapp.category.dto.CreateCategoryRequest
import com.basova.sretaskapp.category.dto.UpdateCategoryRequest

interface CategoryService {

    fun create(request: CreateCategoryRequest): CategoryResponse

    fun findById(id: Long): CategoryResponse

    fun findAll(): List<CategoryResponse>

    fun update(id: Long, request: UpdateCategoryRequest): CategoryResponse

    fun delete(id: Long)
}