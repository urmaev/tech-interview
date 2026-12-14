package io.github.urmaev.kotlin.service.model

import java.time.Instant
import java.util.UUID

/** Promo code. */
data class PromoCode(
    val id: UUID,
    val code: String,
    val category: String,
    val maxActivations: Int,
    val activatedCount: Int,
    val validUntil: Instant,
) {
    /** True if [now] is after [validUntil]. */
    fun isExpired(now: Instant) = now.isAfter(validUntil)

    /** True if the activation limit is reached. */
    fun isExhausted() = activatedCount >= maxActivations
}
