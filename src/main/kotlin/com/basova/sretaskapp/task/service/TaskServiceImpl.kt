package com.basova.sretaskapp.task.service

import com.basova.sretaskapp.category.entity.Category
import com.basova.sretaskapp.category.repository.CategoryRepository
import com.basova.sretaskapp.common.exception.CategoryNotFoundException
import com.basova.sretaskapp.common.exception.TaskNotFoundException
import com.basova.sretaskapp.task.dto.CreateTaskRequest
import com.basova.sretaskapp.task.dto.TaskResponse
import com.basova.sretaskapp.task.dto.UpdateTaskRequest
import com.basova.sretaskapp.task.entity.Task
import com.basova.sretaskapp.task.mapper.TaskMapper
import com.basova.sretaskapp.task.repository.TaskRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import kotlin.collections.map

@Service
class TaskServiceImpl(
    private val taskRepository: TaskRepository,
    private val categoryRepository: CategoryRepository
) : TaskService {

    @Transactional
    override fun create(request: CreateTaskRequest): TaskResponse {
        val category = request.categoryId?.let {
            findCategoryById(it)
        }

        val task = Task(
            title = request.title.trim(),
            description = request.description?.trim(),
            completed = request.completed,
            category = category
        )

        val savedTask = taskRepository.save(task)

        return TaskMapper.toResponse(savedTask)
    }

    @Transactional(readOnly = true)
    override fun findById(id: Long): TaskResponse {
        val task = findTaskById(id)

        return TaskMapper.toResponse(task)
    }

    @Transactional(readOnly = true)
    override fun findAll(): List<TaskResponse> {
        return taskRepository.findAll()
            .map { TaskMapper.toResponse(it) }
    }

    @Transactional
    override fun update(
        id: Long,
        request: UpdateTaskRequest
    ): TaskResponse {
        val task = findTaskById(id)

        val category = request.categoryId?.let {
            findCategoryById(it)
        }

        task.title = request.title.trim()
        task.description = request.description?.trim()
        task.completed = request.completed
        task.category = category

        return TaskMapper.toResponse(task)
    }

    @Transactional
    override fun delete(id: Long) {
        val task = findTaskById(id)

        taskRepository.delete(task)
    }

    private fun findTaskById(id: Long): Task {
        return taskRepository.findById(id)
            .orElseThrow {
                TaskNotFoundException(id)
            }
    }

    private fun findCategoryById(id: Long): Category {
        return categoryRepository.findById(id)
            .orElseThrow {
                CategoryNotFoundException(id)
            }
    }
}

