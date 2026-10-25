package com.basova.sretaskapp.common.metrics

import com.basova.sretaskapp.common.exception.CategoryNotFoundException
import com.basova.sretaskapp.common.exception.TaskNotFoundException
import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Component
import io.micrometer.core.instrument.LongTaskTimer

enum class MetricEntity(val value: String) {
    TASK("task"),
    CATEGORY("category")
}

enum class MetricOperation(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    GET("get"),
    LIST("list")
}

enum class MetricOutcome(val value: String) {
    SUCCESS("success"),
    CONFLICT("conflict"),
    NOT_FOUND("not_found"),
    ERROR("error")
}

@Component
class BusinessMetrics(
    private val registry: MeterRegistry
) {
    fun <T> measure(
        entity: MetricEntity,
        operation: MetricOperation,
        block: () -> T
    ): T {
        val sample = Timer.start(registry)

        val activeSample = LongTaskTimer.builder(IN_PROGRESS)
            .tags("entity", entity.value, "operation", operation.value)
            .register(registry)
            .start()

        var outcome = MetricOutcome.SUCCESS

        try {
            return block()
        } catch (e: Exception) {
            outcome = when (e) {
                is DataIntegrityViolationException -> MetricOutcome.CONFLICT
                is CategoryNotFoundException,
                is TaskNotFoundException -> MetricOutcome.NOT_FOUND
                else -> MetricOutcome.ERROR
            }
            throw e
        } finally {
            activeSample.stop()

            val tags = arrayOf(
                ENTITY, entity.value,
                OPERATION, operation.value,
                OUTCOME, outcome.value
            )

            val timer = Timer.builder(DURATION)
                .tags(*tags)
                .publishPercentileHistogram()
                .minimumExpectedValue(MIN_RESPONSE_TIME)
                .maximumExpectedValue(MAX_RESPONSE_TIME)
                .register(registry)

            val durationNs = sample.stop(timer)

            Counter.builder(OPERATIONS)
                .tags(*tags)
                .register(registry)
                .increment()

            val slowCounter = Counter.builder(SLOW_OPERATIONS)
                .tags(*tags)
                .register(registry)

            if (durationNs >= SLOW_THRESHOLD.toNanos()) {
                slowCounter.increment()
            }
        }
    }
}