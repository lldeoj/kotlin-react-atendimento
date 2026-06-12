package com.flowpay.controller

import com.flowpay.Application
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.testcontainers.containers.GenericContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.utility.DockerImageName

@SpringBootTest(classes = [Application::class], webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class MonitoringControllerIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    companion object {
        @Container
        @JvmStatic
        val mongoContainer = GenericContainer(DockerImageName.parse("mongo:6.0"))
            .withExposedPorts(27017)

        @Container
        @JvmStatic
        val rabbitmqContainer = GenericContainer(DockerImageName.parse("rabbitmq:3-management"))
            .withExposedPorts(5672, 15672)
    }

    @Test
    fun testListAttendants() {
        mockMvc.perform(get("/attendants"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$").isArray)
    }

    @Test
    fun testQueueForTeam() {
        mockMvc.perform(get("/teams/Cartao/queue"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$").isArray)
    }

    @Test
    fun testMetrics() {
        mockMvc.perform(get("/metrics"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.queueSizes").exists())
            .andExpect(jsonPath("$.attendantsLoad").exists())
            .andExpect(jsonPath("$.avgWaitSeconds").exists())
            .andExpect(jsonPath("$.queueSizes.Cartao").exists())
            .andExpect(jsonPath("$.queueSizes.Emprestimo").exists())
            .andExpect(jsonPath("$.queueSizes.Outros").exists())
    }
}
