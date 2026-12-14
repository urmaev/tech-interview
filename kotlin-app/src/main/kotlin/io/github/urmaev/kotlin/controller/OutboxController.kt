package io.github.urmaev.kotlin.controller

import io.github.urmaev.kotlin.controller.response.OutboxPublishResponse
import io.github.urmaev.kotlin.service.PromoCodeEventPublisher
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RestController

/** Endpoint for the external scheduler that drives the Kafka outbox. */
@Tag(name = "Outbox", description = "Sending PromoCodeActivated events to Kafka")
@RestController
class OutboxController(private val eventPublisher: PromoCodeEventPublisher) {

    @Operation(
        summary = "Send a batch of PENDING events",
        description = "Called on a schedule by an external scheduler. Safe to call from several instances " +
            "at once: rows are taken with FOR UPDATE SKIP LOCKED. Returns how many rows were processed.",
    )
    @PostMapping("/outbox/promo-code-events/publish")
    fun publish() = OutboxPublishResponse(eventPublisher.publishPending())
}
