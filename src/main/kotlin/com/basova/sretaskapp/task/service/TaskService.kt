package com.basova.sretaskapp.task.service

import com.basova.sretaskapp.task.dto.CreateTaskRequest
import com.basova.sretaskapp.task.dto.TaskResponse
import com.basova.sretaskapp.task.dto.UpdateTaskRequest

interface TaskService {

    fun create(request: CreateTaskRequest): TaskResponse

    fun findById(id: Long): TaskResponse

    fun findAll(): List<TaskResponse>

    fun update(id: Long, request: UpdateTaskRequest): TaskResponse

    fun delete(id: Long)
}