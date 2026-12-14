package io.github.urmaev.kotlin.controller

import io.github.urmaev.kotlin.controller.request.PromoActivationRequest
import io.github.urmaev.kotlin.controller.response.PromoCodeActivationResponse
import io.github.urmaev.kotlin.controller.response.toResponse
import io.github.urmaev.kotlin.facade.PromoCodeFacade
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/** REST API for promo code activation. */
@Tag(name = "Promo codes")
@RestController
class PromoCodeController(private val facade: PromoCodeFacade) {

    @Operation(summary = "Activate a promo code for a client")
    @ApiResponse(responseCode = "201", description = "Activated, or the same request was repeated with the same Idempotency-Key")
    @ApiResponse(responseCode = "404", description = "Promo code not found")
    @ApiResponse(responseCode = "422", description = "Limit reached, expired, client not eligible or already activated")
    @ApiResponse(responseCode = "409", description = "Concurrent activation, retry the request")
    @PostMapping("/promo-codes/{code}/activations")
    @ResponseStatus(HttpStatus.CREATED)
    fun activate(
        @PathVariable code: String,
        @RequestHeader("Idempotency-Key") idempotencyKey: String,
        @RequestBody request: PromoActivationRequest,
    ): PromoCodeActivationResponse = facade.activate(code, idempotencyKey, request.clientId).toResponse()
}
