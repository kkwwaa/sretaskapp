package com.basova.sretaskapp.task.controller

import com.basova.sretaskapp.common.metrics.BusinessMetrics
import com.basova.sretaskapp.common.metrics.MetricEntity
import com.basova.sretaskapp.common.metrics.MetricOperation
import com.basova.sretaskapp.task.dto.CreateTaskRequest
import com.basova.sretaskapp.task.dto.TaskResponse
import com.basova.sretaskapp.task.dto.UpdateTaskRequest
import com.basova.sretaskapp.task.service.TaskService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

import org.springframework.beans.factory.annotation.Value
import org.springframework.web.bind.annotation.RequestHeader

@RestController
@RequestMapping("/api/tasks")
class TaskController(
    private val taskService: TaskService,
    private val businessMetrics: BusinessMetrics,

    @Value($$"${sre.demo.enabled:false}")
    private val demoEnabled: Boolean
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestBody request: CreateTaskRequest
    ): TaskResponse {
        return businessMetrics.measure(MetricEntity.TASK,MetricOperation.CREATE) { taskService.create(request) }
    }

    @GetMapping("/{id}")
    fun findById(
        @PathVariable id: Long
    ): TaskResponse {
        return businessMetrics.measure(MetricEntity.TASK,MetricOperation.GET) { taskService.findById(id) }
    }

    @GetMapping
    fun findAll(
        @RequestHeader("X-SRE-Demo", required = false)
        demo: String?
    ): List<TaskResponse> {
        return businessMetrics.measure(
            MetricEntity.TASK,
            MetricOperation.LIST
        ) {
            if (demoEnabled) {
                when (demo) {
                    "error" -> throw IllegalStateException("Simulated SRE error")
                    "slow" -> Thread.sleep(1000)
                }
            }

            taskService.findAll()
        }
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestBody request: UpdateTaskRequest
    ): TaskResponse {
        return businessMetrics.measure(MetricEntity.TASK,MetricOperation.UPDATE) { taskService.update(id, request) }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @PathVariable id: Long
    ) {
        return businessMetrics.measure(MetricEntity.TASK,MetricOperation.DELETE) { taskService.delete(id) }
    }
}