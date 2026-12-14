package io.github.urmaev.kotlin.facade

import io.github.urmaev.kotlin.client.ClientServiceApiClient
import io.github.urmaev.kotlin.service.ActivationRejectedException
import io.github.urmaev.kotlin.service.PromoCodeNotFoundException
import io.github.urmaev.kotlin.service.PromoCodeService
import io.github.urmaev.kotlin.service.model.PromoCodeActivation
import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.resilience.annotation.Retryable
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

/** Promo code activation flow: validation, external eligibility check and the DB write. */
@Service
class PromoCodeFacade(
    private val promoCodeService: PromoCodeService,
    private val clientServiceApiClient: ClientServiceApiClient,
) {

    /**
     * Activates promo code [code] for [clientId].
     *
     * Repeating a request with the same [idempotencyKey] returns the existing activation.
     * Not transactional: the external HTTP call stays outside the DB transaction.
     * The Kafka event is written to the outbox (PENDING) by [PromoCodeService.activate]
     * and sent later by [io.github.urmaev.kotlin.service.PromoCodeEventPublisher].
     * On an optimistic lock conflict the whole flow is retried; after that the client gets 409.
     *
     * @throws PromoCodeNotFoundException if the code does not exist
     * @throws ActivationRejectedException if a business rule is violated
     */
    @Retryable(includes = [OptimisticLockingFailureException::class], maxRetries = 3, delay = 50, multiplier = 2.0)
    fun activate(code: String, idempotencyKey: String, clientId: UUID): PromoCodeActivation {
        val promoCode = promoCodeService.findByCode(code) ?: throw PromoCodeNotFoundException(code)

        val existing = promoCodeService.findActivation(idempotencyKey)
        if (existing != null) {
            if (existing.promoCodeId != promoCode.id || existing.clientId != clientId) {
                throw ActivationRejectedException("Idempotency-Key was already used for another request")
            }
            return existing
        }

        if (promoCode.isExpired(Instant.now())) {
            throw ActivationRejectedException("Promo code has expired")
        }
        if (!clientServiceApiClient.isEligible(clientId, promoCode.category)) {
            throw ActivationRejectedException("Client is not eligible for this promo code")
        }

        return promoCodeService.activate(promoCode.id, clientId, idempotencyKey)
    }
}
