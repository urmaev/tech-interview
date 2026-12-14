package io.github.urmaev.kotlin.controller.response

/**
 * Result of one outbox run.
 *
 * @property processed number of PENDING rows taken in this run (sent or failed)
 */
data class OutboxPublishResponse(val processed: Int)
