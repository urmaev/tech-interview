package io.github.urmaev.kotlin.service

/** Promo code does not exist (404). */
class PromoCodeNotFoundException(code: String) : RuntimeException("Promo code $code not found")

/** Activation rejected by a business rule (422). */
class ActivationRejectedException(message: String) : RuntimeException(message)
