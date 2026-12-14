package io.github.urmaev.kotlin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.resilience.annotation.EnableResilientMethods

/**
 * Promo code activation service.
 *
 * [EnableResilientMethods] turns on [org.springframework.resilience.annotation.Retryable].
 */
@SpringBootApplication
@EnableResilientMethods
class Application

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}
