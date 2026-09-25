package com.basova.sretaskapp.task.mapper

import com.basova.sretaskapp.task.dto.TaskResponse
import com.basova.sretaskapp.task.entity.Task

object TaskMapper {

    fun toResponse(task: Task): TaskResponse {
        return TaskResponse(
            id = requireNotNull(task.id),
            title = task.title,
            description = task.description,
            completed = task.completed,
            categoryId = task.category?.id
        )
    }
}