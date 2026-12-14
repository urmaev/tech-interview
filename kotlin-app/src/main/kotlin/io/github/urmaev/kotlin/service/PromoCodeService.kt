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

@Service
class PromoCodeService(
    private val promoCodeRepository: PromoCodeRepository,
    private val activationRepository: PromoCodeActivationRepository,
) {

    fun findByCode(code: String): PromoCode? = promoCodeRepository.findByCode(code)?.toModel()

    fun findActivation(idempotencyKey: String): PromoCodeActivation? =
        activationRepository.findByIdempotencyKey(idempotencyKey)?.toModel()

    // Rules are checked and the counter incremented in one transaction.
    // A parallel activation of the same code fails on commit (@Version) and is retried by the facade.
    // UNIQUE (promo_code_id, client_id) and UNIQUE (idempotency_key) back this up at the DB level.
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
