package io.github.urmaev.kotlin.client

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

interface KafkaProducer {
    fun send(topic: String, key: String, payloadJson: String)
}

// Stub so the app starts without Kafka.
@Component
class LoggingKafkaProducer : KafkaProducer {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun send(topic: String, key: String, payloadJson: String) {
        log.info("Kafka [{}] key={} payload={}", topic, key, payloadJson)
    }
}
