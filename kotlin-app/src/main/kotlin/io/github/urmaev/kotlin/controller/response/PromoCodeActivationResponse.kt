package io.github.urmaev.kotlin.controller.response

import io.github.urmaev.kotlin.service.model.PromoCodeActivation
import java.time.Instant
import java.util.UUID

/** Successful (or repeated idempotent) promo code activation. */
data class PromoCodeActivationResponse(
    val id: UUID,
    val promoCodeId: UUID,
    val clientId: UUID,
    val activatedAt: Instant,
)

/** Maps the service model to the API response. */
fun PromoCodeActivation.toResponse() = PromoCodeActivationResponse(id, promoCodeId, clientId, activatedAt)
