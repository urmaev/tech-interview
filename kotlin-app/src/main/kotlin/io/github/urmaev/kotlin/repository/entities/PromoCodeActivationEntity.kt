package io.github.urmaev.kotlin.repository.entities

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * Row of `promo_code_activation`: one activation of a promo code by a client.
 *
 * @property eventState outbox state of the Kafka event
 * @property eventAttempts failed attempts to send the event
 */
@Entity
@Table(name = "promo_code_activation")
class PromoCodeActivationEntity(
    @Id val id: UUID,
    val promoCodeId: UUID,
    val clientId: UUID,
    val idempotencyKey: String,
    val activatedAt: Instant,
    @Enumerated(EnumType.STRING) var eventState: EventState = EventState.PENDING,
    var eventAttempts: Int = 0,
)
