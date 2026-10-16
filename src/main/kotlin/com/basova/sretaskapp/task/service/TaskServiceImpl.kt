package com.basova.sretaskapp.task.service

import com.basova.sretaskapp.category.entity.Category
import com.basova.sretaskapp.category.repository.CategoryRepository
import com.basova.sretaskapp.common.EVENT_ACTION
import com.basova.sretaskapp.common.TASK_CREATED
import com.basova.sretaskapp.common.TASK_DELETED
import com.basova.sretaskapp.common.TASK_ID
import com.basova.sretaskapp.common.TASK_NOT_FOUND
import com.basova.sretaskapp.common.TASK_NOT_FOUND_LOG
import com.basova.sretaskapp.common.TASK_UPDATED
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
import org.slf4j.LoggerFactory

@Service
class TaskServiceImpl(
    private val taskRepository: TaskRepository,
    private val categoryRepository: CategoryRepository
) : TaskService {
    private val log = LoggerFactory.getLogger(TaskServiceImpl::class.java)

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

        log.atInfo()
            .addKeyValue(EVENT_ACTION, TASK_CREATED)
            .addKeyValue(TASK_ID, savedTask.id)
            .log("Task created")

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

        log.atInfo()
            .addKeyValue(EVENT_ACTION, TASK_UPDATED)
            .addKeyValue(TASK_ID, id)
            .log("Task updated")

        return TaskMapper.toResponse(task)
    }

    @Transactional
    override fun delete(id: Long) {
        val task = findTaskById(id)

        taskRepository.delete(task)

        log.atInfo()
            .addKeyValue(EVENT_ACTION, TASK_DELETED)
            .addKeyValue(TASK_ID, id)
            .log("Task deleted")
    }

    private fun findTaskById(id: Long): Task {
        return taskRepository.findById(id)
            .orElseThrow {
                log.atWarn()
                    .addKeyValue(EVENT_ACTION, TASK_NOT_FOUND_LOG)
                    .addKeyValue(TASK_ID, id)
                    .log(TASK_NOT_FOUND)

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

