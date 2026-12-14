package io.github.urmaev.kotlin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.resilience.annotation.EnableResilientMethods
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableResilientMethods // turns on @Retryable
@EnableScheduling
class Application

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}
