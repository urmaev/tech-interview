package io.github.urmaev.kotlin.service

class PromoCodeNotFoundException(code: String) : RuntimeException("Promo code $code not found")

class ActivationRejectedException(message: String) : RuntimeException(message)
