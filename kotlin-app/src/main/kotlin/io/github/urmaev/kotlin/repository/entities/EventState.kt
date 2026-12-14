package io.github.urmaev.kotlin.repository.entities

/** Outbox state of the PromoCodeActivated event. */
enum class EventState {
    /** Waiting to be sent. */
    PENDING,

    /** Accepted by Kafka. */
    SENT,

    /** Not sent after the maximum number of attempts; needs manual handling. */
    UNSUCCESSFUL,
}
