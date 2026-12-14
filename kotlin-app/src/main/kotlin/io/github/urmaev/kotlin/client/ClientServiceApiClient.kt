package io.github.urmaev.kotlin.client

import org.springframework.stereotype.Component
import java.util.UUID

/** Client of the external client service. */
interface ClientServiceApiClient {

    /**
     * Checks that the client is ACTIVE and belongs to [promoCodeCategory].
     * External HTTP call, so it is made outside the DB transaction.
     */
    fun isEligible(clientId: UUID, promoCodeCategory: String): Boolean
}

/** Stub so the app starts without the real client service: every client is eligible. */
@Component
class StubClientServiceApiClient : ClientServiceApiClient {
    override fun isEligible(clientId: UUID, promoCodeCategory: String) = true
}
