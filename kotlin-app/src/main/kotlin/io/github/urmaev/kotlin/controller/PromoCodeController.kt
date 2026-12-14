package io.github.urmaev.kotlin.controller

import io.github.urmaev.kotlin.controller.request.PromoActivationRequest
import io.github.urmaev.kotlin.controller.response.PromoCodeActivationResponse
import io.github.urmaev.kotlin.controller.response.toResponse
import io.github.urmaev.kotlin.facade.PromoCodeFacade
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class PromoCodeController(private val facade: PromoCodeFacade) {

    @PostMapping("/promo-codes/{code}/activations")
    @ResponseStatus(HttpStatus.CREATED)
    fun activate(
        @PathVariable code: String,
        @RequestHeader("Idempotency-Key") idempotencyKey: String,
        @RequestBody request: PromoActivationRequest,
    ): PromoCodeActivationResponse = facade.activate(code, idempotencyKey, request.clientId).toResponse()
}
