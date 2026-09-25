package com.basova.sretaskapp.task.repository

import com.basova.sretaskapp.task.entity.Task
import org.springframework.data.jpa.repository.JpaRepository

interface TaskRepository: JpaRepository<Task, Long> {
}