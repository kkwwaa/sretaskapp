package com.basova.sretaskapp.task.dto

data class UpdateTaskRequest(
    val title: String,
    val description: String?,
    val completed: Boolean,
    val categoryId: Long?
)