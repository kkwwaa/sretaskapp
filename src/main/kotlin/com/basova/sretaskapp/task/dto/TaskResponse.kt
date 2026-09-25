package com.basova.sretaskapp.task.dto

data class TaskResponse(
    val id: Long,
    val title: String,
    val description: String?,
    val completed: Boolean,
    val categoryId: Long?
)