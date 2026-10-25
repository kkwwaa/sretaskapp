package com.basova.sretaskapp.category.controller

import com.basova.sretaskapp.category.dto.CategoryResponse
import com.basova.sretaskapp.category.dto.CreateCategoryRequest
import com.basova.sretaskapp.category.dto.UpdateCategoryRequest
import com.basova.sretaskapp.category.service.CategoryService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import com.basova.sretaskapp.common.metrics.BusinessMetrics
import com.basova.sretaskapp.common.metrics.MetricEntity
import com.basova.sretaskapp.common.metrics.MetricOperation

@RestController
@RequestMapping("/api/categories")
class CategoryController(
    private val categoryService: CategoryService,
    private val businessMetrics: BusinessMetrics
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestBody request: CreateCategoryRequest
    ): CategoryResponse {
        return businessMetrics.measure(MetricEntity.CATEGORY,MetricOperation.CREATE) { categoryService.create(request) }
    }

    @GetMapping("/{id}")
    fun findById(
        @PathVariable id: Long
    ): CategoryResponse {
        return businessMetrics.measure(MetricEntity.CATEGORY,MetricOperation.GET) { categoryService.findById(id) }
    }

    @GetMapping
    fun findAll(): List<CategoryResponse> {
        return businessMetrics.measure(MetricEntity.CATEGORY,MetricOperation.LIST) { categoryService.findAll() }
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestBody request: UpdateCategoryRequest
    ): CategoryResponse {
        return businessMetrics.measure(MetricEntity.CATEGORY,MetricOperation.UPDATE) { categoryService.update(id, request) }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @PathVariable id: Long
    ) {
        return businessMetrics.measure(MetricEntity.CATEGORY,MetricOperation.DELETE) { categoryService.delete(id) }
    }
}