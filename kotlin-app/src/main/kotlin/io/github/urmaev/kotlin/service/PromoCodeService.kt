package io.github.urmaev.kotlin.service

import io.github.urmaev.kotlin.repository.PromoCodeActivationRepository
import io.github.urmaev.kotlin.repository.PromoCodeRepository
import io.github.urmaev.kotlin.repository.entities.PromoCodeActivationEntity
import io.github.urmaev.kotlin.service.model.PromoCode
import io.github.urmaev.kotlin.service.model.PromoCodeActivation
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

/** Promo code reads and the transactional part of the activation. */
@Service
class PromoCodeService(
    private val promoCodeRepository: PromoCodeRepository,
    private val activationRepository: PromoCodeActivationRepository,
) {

    /** Promo code by its code, or null. */
    fun findByCode(code: String): PromoCode? = promoCodeRepository.findByCode(code)?.toModel()

    /** Activation created by an earlier request with [idempotencyKey], or null. */
    fun findActivation(idempotencyKey: String): PromoCodeActivation? =
        activationRepository.findByIdempotencyKey(idempotencyKey)?.toModel()

    /**
     * Checks the limit and per-client uniqueness, increments the counter and saves the activation
     * with a PENDING event, all in one transaction.
     *
     * A parallel activation of the same code fails on commit (`@Version`) and is retried by the facade.
     * `UNIQUE (promo_code_id, client_id)` and `UNIQUE (idempotency_key)` back this up at the DB level.
     *
     * @throws ActivationRejectedException if the limit is reached or the client already activated the code
     */
    @Transactional
    fun activate(promoCodeId: UUID, clientId: UUID, idempotencyKey: String): PromoCodeActivation {
        val promoCode = promoCodeRepository.findById(promoCodeId).orElseThrow()
        if (promoCode.toModel().isExhausted()) {
            throw ActivationRejectedException("Promo code activation limit reached")
        }
        if (activationRepository.existsByPromoCodeIdAndClientId(promoCodeId, clientId)) {
            throw ActivationRejectedException("Client has already activated this promo code")
        }

        promoCode.activatedCount++
        return activationRepository.save(
            PromoCodeActivationEntity(
                id = UUID.randomUUID(),
                promoCodeId = promoCodeId,
                clientId = clientId,
                idempotencyKey = idempotencyKey,
                activatedAt = Instant.now(),
            )
        ).toModel()
    }
}
