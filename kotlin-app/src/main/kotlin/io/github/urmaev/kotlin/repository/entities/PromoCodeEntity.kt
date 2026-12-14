package io.github.urmaev.kotlin.repository.entities

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.time.Instant
import java.util.UUID

/**
 * Row of `promo_code`.
 *
 * @property version optimistic lock: concurrent activations of one code (from any instance) conflict on commit
 */
@Entity
@Table(name = "promo_code")
class PromoCodeEntity(
    @Id val id: UUID,
    val code: String,
    val category: String,
    val maxActivations: Int,
    var activatedCount: Int,
    val validUntil: Instant,
    @Version var version: Long = 0,
)
