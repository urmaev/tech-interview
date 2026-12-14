package io.github.urmaev.kotlin.controller

import io.github.urmaev.kotlin.controller.response.ErrorResponse
import io.github.urmaev.kotlin.service.ActivationRejectedException
import io.github.urmaev.kotlin.service.PromoCodeNotFoundException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

/** Maps exceptions to HTTP statuses and an [ErrorResponse] body. */
@RestControllerAdvice
class PromoCodeExceptionHandler {

    /** 404: promo code not found. */
    @ExceptionHandler(PromoCodeNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun notFound(e: PromoCodeNotFoundException) = ErrorResponse(e.message!!)

    /** 422: a business rule rejected the activation. */
    @ExceptionHandler(ActivationRejectedException::class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    fun rejected(e: ActivationRejectedException) = ErrorResponse(e.message!!)

    /** 409: optimistic lock retries exhausted, or a parallel duplicate request hit a unique constraint. */
    @ExceptionHandler(OptimisticLockingFailureException::class, DataIntegrityViolationException::class)
    @ResponseStatus(HttpStatus.CONFLICT)
    fun conflict() = ErrorResponse("Concurrent activation, please retry")
}
