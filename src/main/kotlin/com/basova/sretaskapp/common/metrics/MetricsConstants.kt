package com.basova.sretaskapp.common.metrics

import java.time.Duration

const val DURATION = "sre.business.operation.duration"
const val OPERATIONS = "sre.business.operations"
const val IN_PROGRESS = "sre.business.operations.in.progress"
const val SLOW_OPERATIONS = "sre.business.slow.operations"

const val ENTITY = "entity"
const val OPERATION = "operation"
const val OUTCOME = "outcome"

val MIN_RESPONSE_TIME: Duration? = Duration.ofMillis(1)
val MAX_RESPONSE_TIME: Duration? = Duration.ofSeconds(10)
val SLOW_THRESHOLD = Duration.ofMillis(500)
