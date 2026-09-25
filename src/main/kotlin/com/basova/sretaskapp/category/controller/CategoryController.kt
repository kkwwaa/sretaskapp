package com.basova.sretaskapp.category.controller

import com.basova.sretaskapp.category.dto.CategoryResponse
import com.basova.sretaskapp.category.dto.CreateCategoryRequest
import com.basova.sretaskapp.category.dto.UpdateCategoryRequest
import com.basova.sretaskapp.category.service.CategoryService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/categories")
class CategoryController(
    private val categoryService: CategoryService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestBody request: CreateCategoryRequest
    ): CategoryResponse {
        return categoryService.create(request)
    }

    @GetMapping("/{id}")
    fun findById(
        @PathVariable id: Long
    ): CategoryResponse {
        return categoryService.findById(id)
    }

    @GetMapping
    fun findAll(): List<CategoryResponse> {
        return categoryService.findAll()
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestBody request: UpdateCategoryRequest
    ): CategoryResponse {
        return categoryService.update(id, request)
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @PathVariable id: Long
    ) {
        categoryService.delete(id)
    }
}