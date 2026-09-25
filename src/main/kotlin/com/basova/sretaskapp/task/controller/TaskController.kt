package com.basova.sretaskapp.task.controller

import com.basova.sretaskapp.task.dto.CreateTaskRequest
import com.basova.sretaskapp.task.dto.TaskResponse
import com.basova.sretaskapp.task.dto.UpdateTaskRequest
import com.basova.sretaskapp.task.service.TaskService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/tasks")
class TaskController(
    private val taskService: TaskService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestBody request: CreateTaskRequest
    ): TaskResponse {
        return taskService.create(request)
    }

    @GetMapping("/{id}")
    fun findById(
        @PathVariable id: Long
    ): TaskResponse {
        return taskService.findById(id)
    }

    @GetMapping
    fun findAll(): List<TaskResponse> {
        return taskService.findAll()
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestBody request: UpdateTaskRequest
    ): TaskResponse {
        return taskService.update(id, request)
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @PathVariable id: Long
    ) {
        taskService.delete(id)
    }
}