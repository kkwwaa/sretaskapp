package com.basova.sretaskapp.category.service

import com.basova.sretaskapp.category.dto.CategoryResponse
import com.basova.sretaskapp.category.dto.CreateCategoryRequest
import com.basova.sretaskapp.category.dto.UpdateCategoryRequest
import com.basova.sretaskapp.category.entity.Category
import com.basova.sretaskapp.category.mapper.CategoryMapper
import com.basova.sretaskapp.category.repository.CategoryRepository
import com.basova.sretaskapp.common.CATEGORY_CREATED
import com.basova.sretaskapp.common.CATEGORY_DELETED
import com.basova.sretaskapp.common.CATEGORY_ID
import com.basova.sretaskapp.common.CATEGORY_NOT_FOUND
import com.basova.sretaskapp.common.CATEGORY_NOT_FOUND_LOG
import com.basova.sretaskapp.common.CATEGORY_UPDATED
import com.basova.sretaskapp.common.EVENT_ACTION
import com.basova.sretaskapp.common.exception.CategoryNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.slf4j.LoggerFactory

@Service
class CategoryServiceImpl(
    private val categoryRepository: CategoryRepository
) : CategoryService {
    private val log = LoggerFactory.getLogger(CategoryServiceImpl::class.java)

    @Transactional
    override fun create(request: CreateCategoryRequest): CategoryResponse {
        val category = Category(
            name = request.name.trim()
        )

        val savedCategory = categoryRepository.saveAndFlush(category)

        log.atInfo()
            .addKeyValue(EVENT_ACTION, CATEGORY_CREATED)
            .addKeyValue(CATEGORY_ID, savedCategory.id)
            .log("Category created")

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
        categoryRepository.flush()

        log.atInfo()
            .addKeyValue(EVENT_ACTION, CATEGORY_UPDATED)
            .addKeyValue(CATEGORY_ID, id)
            .log("Category updated")

        return CategoryMapper.toResponse(category)
    }

    @Transactional
    override fun delete(id: Long) {
        val category = findCategoryById(id)

        categoryRepository.delete(category)
        categoryRepository.flush()

        log.atInfo()
            .addKeyValue(EVENT_ACTION, CATEGORY_DELETED)
            .addKeyValue(CATEGORY_ID, id)
            .log("Category deleted")
    }

    private fun findCategoryById(id: Long): Category {
        return categoryRepository.findById(id)
            .orElseThrow {
                log.atWarn()
                    .addKeyValue(EVENT_ACTION, CATEGORY_NOT_FOUND_LOG)
                    .addKeyValue(CATEGORY_ID, id)
                    .log(CATEGORY_NOT_FOUND)

                CategoryNotFoundException(id)
            }
    }
}