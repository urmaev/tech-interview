package io.github.urmaev.kotlin.client

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

/** Sends messages to Kafka. */
interface KafkaProducer {

    /** Sends [payloadJson] to [topic]; throws if the broker did not accept the message. */
    fun send(topic: String, key: String, payloadJson: String)
}

/** Stub so the app starts without Kafka: only logs the message. */
@Component
class LoggingKafkaProducer : KafkaProducer {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun send(topic: String, key: String, payloadJson: String) {
        log.info("Kafka [{}] key={} payload={}", topic, key, payloadJson)
    }
}
