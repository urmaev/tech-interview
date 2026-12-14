package io.github.urmaev.kotlin.service.model

import java.time.Instant
import java.util.UUID

// Kafka event payload
data class PromoCodeActivated(
    val activationId: UUID,
    val promoCodeId: UUID,
    val clientId: UUID,
    val activatedAt: Instant,
)
