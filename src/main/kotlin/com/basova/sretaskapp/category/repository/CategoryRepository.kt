package com.basova.sretaskapp.category.repository

import com.basova.sretaskapp.category.entity.Category
import org.springframework.data.jpa.repository.JpaRepository

interface CategoryRepository: JpaRepository<Category, Long> {
}