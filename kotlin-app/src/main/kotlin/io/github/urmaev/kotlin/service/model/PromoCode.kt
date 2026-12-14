package io.github.urmaev.kotlin.service.model

import java.time.Instant
import java.util.UUID

data class PromoCode(
    val id: UUID,
    val code: String,
    val category: String,
    val maxActivations: Int,
    val activatedCount: Int,
    val validUntil: Instant,
) {
    fun isExpired(now: Instant) = now.isAfter(validUntil)

    fun isExhausted() = activatedCount >= maxActivations
}
