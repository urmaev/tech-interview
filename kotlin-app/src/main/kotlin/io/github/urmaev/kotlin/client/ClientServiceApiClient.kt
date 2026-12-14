package io.github.urmaev.kotlin.client

import org.springframework.stereotype.Component
import java.util.UUID

interface ClientServiceApiClient {
    // external HTTP call
    fun isEligible(clientId: UUID, promoCodeCategory: String): Boolean
}

// Stub so the app starts without the real client service.
@Component
class StubClientServiceApiClient : ClientServiceApiClient {
    override fun isEligible(clientId: UUID, promoCodeCategory: String) = true
}
