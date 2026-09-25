package com.basova.sretaskapp.category.mapper

import com.basova.sretaskapp.category.dto.CategoryResponse
import com.basova.sretaskapp.category.entity.Category

object CategoryMapper {

    fun toResponse(category: Category): CategoryResponse {
        return CategoryResponse(
            id = requireNotNull(category.id),
            name = category.name
        )
    }
}