package com.basova.sretaskapp.common

const val TASK_NOT_FOUND = "Task not found"
const val CATEGORY_NOT_FOUND = "Category not found"
const val CATEGORY_NAME = "categories_name_key"
const val CATEGORY_DUPLICATE_NAME = "category.duplicate_name"
const val CATEGORY_ALREADY_EXISTS = "Category with this name already exists"
const val FK_TASKS_CATEGORY = "fk_tasks_category"
const val CATEGORY_HAS_TASKS = "category.has_tasks"
const val CATEGORY_CANNOT_DELETE = "Cannot delete category while it contains tasks"
const val DB_CONSTRAINT_VIOLATION = "database.constraint_violation"
const val REQUEST_VIOLATES_DB = "Request violates a database constraint"

fun taskNotFound(id: Long) = "Task with id=$id not found"
fun categoryNotFound(id: Long) = "Category with id=$id not found"
