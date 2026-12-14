package io.github.urmaev.kotlin.repository

import io.github.urmaev.kotlin.repository.entities.PromoCodeEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/** Promo codes. */
interface PromoCodeRepository : JpaRepository<PromoCodeEntity, UUID> {
    fun findByCode(code: String): PromoCodeEntity?
}
