package io.github.urmaev.kotlin.repository

import io.github.urmaev.kotlin.repository.entities.EventState
import io.github.urmaev.kotlin.repository.entities.PromoCodeActivationEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.UUID

interface PromoCodeActivationRepository : JpaRepository<PromoCodeActivationEntity, UUID> {
    fun findByIdempotencyKey(idempotencyKey: String): PromoCodeActivationEntity?

    fun existsByPromoCodeIdAndClientId(promoCodeId: UUID, clientId: UUID): Boolean

    fun findByEventStateAndActivatedAtBefore(eventState: EventState, before: Instant): List<PromoCodeActivationEntity>
}
