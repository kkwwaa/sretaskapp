package com.basova.sretaskapp.common

const val TASK_NOT_FOUND = "Task not found"
const val CATEGORY_NOT_FOUND = "Category not found"
fun taskNotFound(id: Long) = "Task with id=$id not found"
fun categoryNotFound(id: Long) = "Category with id=$id not found"
