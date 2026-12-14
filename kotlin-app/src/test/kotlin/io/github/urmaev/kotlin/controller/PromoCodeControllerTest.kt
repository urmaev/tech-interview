package io.github.urmaev.kotlin.controller

import io.github.urmaev.kotlin.client.ClientServiceApiClient
import io.github.urmaev.kotlin.client.KafkaProducer
import io.github.urmaev.kotlin.facade.PromoCodeFacade
import io.github.urmaev.kotlin.repository.PromoCodeActivationRepository
import io.github.urmaev.kotlin.repository.PromoCodeRepository
import io.github.urmaev.kotlin.repository.entities.EventState
import io.github.urmaev.kotlin.repository.entities.PromoCodeEntity
import io.github.urmaev.kotlin.service.PromoCodeEventPublisher
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.mockito.Mockito.mockingDetails
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant
import java.util.UUID
import java.util.concurrent.Executors
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@SpringBootTest
@AutoConfigureMockMvc
class PromoCodeControllerTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val facade: PromoCodeFacade,
    @Autowired private val promoCodeRepository: PromoCodeRepository,
    @Autowired private val activationRepository: PromoCodeActivationRepository,
) {
    @MockitoBean
    private lateinit var clientServiceApiClient: ClientServiceApiClient

    @MockitoBean
    private lateinit var kafkaProducer: KafkaProducer

    @Test
    fun `activates promo code and sends event`() {
        val promo = createPromoCode()
        val clientId = eligibleClient()

        activate(promo.code, clientId, "key-1").andExpect(status().isCreated)

        assertEquals(1, promoCodeRepository.findByCode(promo.code)!!.activatedCount)
        val activation = activationRepository.findByIdempotencyKey("key-1")!!
        assertEquals(EventState.SENT, activation.eventState)

        val (topic, key, payload) = mockingDetails(kafkaProducer).invocations.single().arguments
        assertEquals(PromoCodeEventPublisher.TOPIC, topic)
        assertEquals(clientId.toString(), key)
        assertTrue((payload as String).contains(activation.id.toString()))
    }

    @Test
    fun `repeated request with same idempotency key returns same activation`() {
        val promo = createPromoCode()
        val clientId = eligibleClient()

        val first = facade.activate(promo.code, "key-2", clientId)
        val second = facade.activate(promo.code, "key-2", clientId)

        assertEquals(first.id, second.id)
        assertEquals(1, promoCodeRepository.findByCode(promo.code)!!.activatedCount)
    }

    @Test
    fun `client cannot activate the same promo code twice`() {
        val promo = createPromoCode()
        val clientId = eligibleClient()

        activate(promo.code, clientId, "key-3").andExpect(status().isCreated)
        activate(promo.code, clientId, "key-4").andExpect(status().isUnprocessableContent)
    }

    @Test
    fun `rejects ineligible client, expired and unknown promo code`() {
        val ineligible = UUID.randomUUID() // mock returns false by default
        activate(createPromoCode().code, ineligible, "key-5").andExpect(status().isUnprocessableContent)

        val expired = createPromoCode(validUntil = Instant.now().minusSeconds(1))
        activate(expired.code, eligibleClient(), "key-6").andExpect(status().isUnprocessableContent)

        activate("UNKNOWN", eligibleClient(), "key-7").andExpect(status().isNotFound)
    }

    @Test
    fun `activation limit holds under concurrent requests`() {
        val promo = createPromoCode(maxActivations = 10)
        val clients = List(30) { eligibleClient() }

        val results = Executors.newFixedThreadPool(10).use { pool ->
            clients.map { clientId ->
                pool.submit<Boolean> {
                    runCatching { facade.activate(promo.code, "key-$clientId", clientId) }.isSuccess
                }
            }.map { it.get() }
        }

        val activatedCount = promoCodeRepository.findByCode(promo.code)!!.activatedCount
        val rows = activationRepository.findAll().count { it.promoCodeId == promo.id }
        assertTrue(activatedCount <= 10)
        assertEquals(activatedCount, rows)
        assertEquals(activatedCount, results.count { it })
    }

    private fun activate(code: String, clientId: UUID, idempotencyKey: String) =
        mockMvc.perform(
            post("/promo-codes/{code}/activations", code)
                .header("Idempotency-Key", idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"clientId":"$clientId"}""")
        )

    private fun createPromoCode(
        maxActivations: Int = 10,
        validUntil: Instant = Instant.now().plusSeconds(3600),
    ) = promoCodeRepository.save(
        PromoCodeEntity(
            id = UUID.randomUUID(),
            code = "CODE-${UUID.randomUUID()}",
            category = "RETAIL",
            maxActivations = maxActivations,
            activatedCount = 0,
            validUntil = validUntil,
        )
    )

    private fun eligibleClient(): UUID {
        val clientId = UUID.randomUUID()
        given(clientServiceApiClient.isEligible(clientId, "RETAIL")).willReturn(true)
        return clientId
    }
}
