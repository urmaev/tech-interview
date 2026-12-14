package io.github.urmaev.kotlin.facade

import io.github.urmaev.kotlin.client.ClientServiceApiClient
import io.github.urmaev.kotlin.service.ActivationRejectedException
import io.github.urmaev.kotlin.service.PromoCodeEventPublisher
import io.github.urmaev.kotlin.service.PromoCodeNotFoundException
import io.github.urmaev.kotlin.service.PromoCodeService
import io.github.urmaev.kotlin.service.model.PromoCodeActivation
import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.resilience.annotation.Retryable
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class PromoCodeFacade(
    private val promoCodeService: PromoCodeService,
    private val clientServiceApiClient: ClientServiceApiClient,
    private val eventPublisher: PromoCodeEventPublisher,
) {

    // Not transactional: the external HTTP call and Kafka stay outside the DB transaction.
    // On an optimistic lock conflict the whole flow is retried; after that the client gets 409.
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

        val activation = promoCodeService.activate(promoCode.id, clientId, idempotencyKey)
        eventPublisher.publish(activation)
        return activation
    }
}
