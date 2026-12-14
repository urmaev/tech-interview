package io.github.urmaev.kotlin.service

import io.github.urmaev.kotlin.client.KafkaProducer
import io.github.urmaev.kotlin.repository.PromoCodeActivationRepository
import io.github.urmaev.kotlin.repository.entities.EventState
import io.github.urmaev.kotlin.repository.entities.PromoCodeActivationEntity
import io.github.urmaev.kotlin.service.model.PromoCodeActivated
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.json.JsonMapper

/**
 * Sends PromoCodeActivated events using a transactional outbox.
 *
 * The activation is saved as PENDING in the same transaction as the counter update.
 * Events are sent only here, when an external scheduler calls
 * `POST /outbox/promo-code-events/publish` (see [io.github.urmaev.kotlin.controller.OutboxController]).
 * Delivery is at-least-once (a crash after send but before commit resends),
 * so the consumer must deduplicate by `activationId`.
 */
@Component
class PromoCodeEventPublisher(
    private val kafkaProducer: KafkaProducer,
    private val activationRepository: PromoCodeActivationRepository,
    private val jsonMapper: JsonMapper,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    /**
     * Sends a batch of PENDING events. A failed send increments `eventAttempts`;
     * after [MAX_ATTEMPTS] the row becomes UNSUCCESSFUL.
     *
     * @return number of rows processed
     */
    @Transactional
    fun publishPending(): Int {
        val batch = activationRepository.findTop100ByEventStateOrderByActivatedAt(EventState.PENDING)
        batch.forEach(::send)
        return batch.size
    }

    /** Sends one event. State changes are saved on commit (dirty checking). */
    private fun send(activation: PromoCodeActivationEntity) {
        val event = PromoCodeActivated(activation.id, activation.promoCodeId, activation.clientId, activation.activatedAt)
        try {
            kafkaProducer.send(TOPIC, activation.clientId.toString(), jsonMapper.writeValueAsString(event))
            activation.eventState = EventState.SENT
        } catch (e: Exception) {
            activation.eventAttempts++
            if (activation.eventAttempts >= MAX_ATTEMPTS) {
                activation.eventState = EventState.UNSUCCESSFUL
            }
            log.warn("Failed to send event for activation {}, attempt {}", activation.id, activation.eventAttempts, e)
        }
    }

    companion object {
        const val TOPIC = "promo-code-activated"
        const val MAX_ATTEMPTS = 5
    }
}
