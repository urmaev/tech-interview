package io.github.urmaev.kotlin.service

import io.github.urmaev.kotlin.client.KafkaProducer
import io.github.urmaev.kotlin.repository.PromoCodeActivationRepository
import io.github.urmaev.kotlin.repository.entities.EventState
import io.github.urmaev.kotlin.service.model.PromoCodeActivated
import io.github.urmaev.kotlin.service.model.PromoCodeActivation
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import java.time.Instant

// The activation is saved as PENDING first, so the event is not lost if Kafka is down:
// resendPending() picks it up later. Delivery is at-least-once, so the consumer
// must deduplicate by activationId.
@Component
class PromoCodeEventPublisher(
    private val kafkaProducer: KafkaProducer,
    private val activationRepository: PromoCodeActivationRepository,
    private val jsonMapper: JsonMapper,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun publish(activation: PromoCodeActivation) {
        val event = PromoCodeActivated(activation.id, activation.promoCodeId, activation.clientId, activation.activatedAt)
        try {
            kafkaProducer.send(TOPIC, activation.clientId.toString(), jsonMapper.writeValueAsString(event))
            markSent(activation)
        } catch (e: Exception) {
            log.warn("Failed to send event for activation {}, will retry", activation.id, e)
        }
    }

    @Scheduled(fixedDelay = 30_000)
    fun resendPending() {
        activationRepository
            .findByEventStateAndActivatedAtBefore(EventState.PENDING, Instant.now().minusSeconds(30))
            .forEach { publish(it.toModel()) }
    }

    private fun markSent(activation: PromoCodeActivation) {
        val entity = activationRepository.findById(activation.id).orElseThrow()
        entity.eventState = EventState.SENT
        activationRepository.save(entity)
    }

    companion object {
        const val TOPIC = "promo-code-activated"
    }
}
