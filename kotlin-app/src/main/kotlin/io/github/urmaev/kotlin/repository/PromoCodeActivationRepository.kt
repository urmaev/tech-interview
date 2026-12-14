package io.github.urmaev.kotlin.repository

import io.github.urmaev.kotlin.repository.entities.EventState
import io.github.urmaev.kotlin.repository.entities.PromoCodeActivationEntity
import jakarta.persistence.LockModeType
import jakarta.persistence.QueryHint
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.QueryHints
import java.util.UUID

/** Promo code activations; the table also serves as the outbox for Kafka events. */
interface PromoCodeActivationRepository : JpaRepository<PromoCodeActivationEntity, UUID> {
    fun findByIdempotencyKey(idempotencyKey: String): PromoCodeActivationEntity?

    fun existsByPromoCodeIdAndClientId(promoCodeId: UUID, clientId: UUID): Boolean

    /**
     * Oldest 100 rows in [eventState], locked with `SELECT ... FOR UPDATE SKIP LOCKED`:
     * each instance takes only rows no other instance is processing.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(QueryHint(name = "jakarta.persistence.lock.timeout", value = "-2"))
    fun findTop100ByEventStateOrderByActivatedAt(eventState: EventState): List<PromoCodeActivationEntity>
}
