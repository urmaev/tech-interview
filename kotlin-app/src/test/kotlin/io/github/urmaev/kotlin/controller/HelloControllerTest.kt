package io.github.urmaev.kotlin.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(HelloController::class)
class HelloControllerTest(@Autowired private val mockMvc: MockMvc) {

    @Test
    fun `hello returns default greeting`() {
        mockMvc.perform(get("/hello"))
            .andExpect(status().isOk)
            .andExpect(content().string("Hello, World!"))
    }

    @Test
    fun `hello returns greeting with name`() {
        mockMvc.perform(get("/hello").param("name", "Alex"))
            .andExpect(status().isOk)
            .andExpect(content().string("Hello, Alex!"))
    }
}
