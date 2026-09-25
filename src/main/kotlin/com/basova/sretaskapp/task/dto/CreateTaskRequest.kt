package com.basova.sretaskapp.task.dto

data class CreateTaskRequest(
    val title: String,
    val description: String?,
    val completed: Boolean = false,
    val categoryId: Long?
)