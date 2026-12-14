package io.github.urmaev.kotlin.service.model

import io.github.urmaev.kotlin.repository.entities.EventState
import java.time.Instant
import java.util.UUID

data class PromoCodeActivation(
    val id: UUID,
    val promoCodeId: UUID,
    val clientId: UUID,
    val idempotencyKey: String,
    val activatedAt: Instant,
    val eventState: EventState,
)
