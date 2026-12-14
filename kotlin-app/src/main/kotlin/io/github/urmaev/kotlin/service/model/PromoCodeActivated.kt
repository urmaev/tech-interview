package io.github.urmaev.kotlin.service.model

import java.time.Instant
import java.util.UUID

/** Kafka event payload; the consumer applies the benefit and deduplicates by [activationId]. */
data class PromoCodeActivated(
    val activationId: UUID,
    val promoCodeId: UUID,
    val clientId: UUID,
    val activatedAt: Instant,
)
