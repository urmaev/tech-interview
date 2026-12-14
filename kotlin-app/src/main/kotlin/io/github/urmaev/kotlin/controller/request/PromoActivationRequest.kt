package io.github.urmaev.kotlin.controller.request

import java.util.UUID

/**
 * Promo code activation request.
 *
 * @property clientId client who activates the promo code
 */
data class PromoActivationRequest(val clientId: UUID)
