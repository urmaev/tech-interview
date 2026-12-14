package io.github.urmaev.kotlin.service

import io.github.urmaev.kotlin.repository.entities.PromoCodeActivationEntity
import io.github.urmaev.kotlin.repository.entities.PromoCodeEntity
import io.github.urmaev.kotlin.service.model.PromoCode
import io.github.urmaev.kotlin.service.model.PromoCodeActivation

fun PromoCodeEntity.toModel() = PromoCode(id, code, category, maxActivations, activatedCount, validUntil)

fun PromoCodeActivationEntity.toModel() =
    PromoCodeActivation(id, promoCodeId, clientId, idempotencyKey, activatedAt, eventState)
