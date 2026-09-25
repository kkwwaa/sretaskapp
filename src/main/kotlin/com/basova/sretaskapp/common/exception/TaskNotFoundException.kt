package com.basova.sretaskapp.common.exception

import com.basova.sretaskapp.common.taskNotFound

class TaskNotFoundException(id: Long) : RuntimeException(taskNotFound(id))