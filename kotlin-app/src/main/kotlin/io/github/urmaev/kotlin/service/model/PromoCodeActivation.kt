package io.github.urmaev.kotlin.service.model

import io.github.urmaev.kotlin.repository.entities.EventState
import java.time.Instant
import java.util.UUID

/** Activation of a promo code by a client. */
data class PromoCodeActivation(
    val id: UUID,
    val promoCodeId: UUID,
    val clientId: UUID,
    val idempotencyKey: String,
    val activatedAt: Instant,
    val eventState: EventState,
    val eventAttempts: Int,
)
