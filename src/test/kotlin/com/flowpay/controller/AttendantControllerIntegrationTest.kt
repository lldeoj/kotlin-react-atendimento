package com.flowpay.controller

import com.flowpay.Application
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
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
class AttendantControllerIntegrationTest {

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
    fun testRegisterAttendant() {
        val attBody = """{
            "id": "att-001",
            "name": "Pedro",
            "team": "Cartao"
        }"""

        mockMvc.perform(
            post("/attendants")
                .contentType(MediaType.APPLICATION_JSON)
                .content(attBody)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value("att-001"))
            .andExpect(jsonPath("$.name").value("Pedro"))
            .andExpect(jsonPath("$.team").value("Cartao"))
            .andExpect(jsonPath("$.capacity").value(3))
            .andExpect(jsonPath("$.currentLoad").value(0))
            .andExpect(jsonPath("$.status").value("ACTIVE"))
    }

    @Test
    fun testUpdateAttendantStatus() {
        // Register attendant
        val attBody = """{
            "id": "att-002",
            "name": "Julia",
            "team": "Emprestimo"
        }"""

        mockMvc.perform(
            post("/attendants")
                .contentType(MediaType.APPLICATION_JSON)
                .content(attBody)
        )
            .andExpect(status().isOk)

        // Update status
        mockMvc.perform(
            put("/attendants/att-002/status?status=OFFLINE")
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("OFFLINE"))
    }

    @Test
    fun testClaimNextWhenNoQueue() {
        // Register attendant
        val attBody = """{
            "id": "att-003",
            "name": "Lucas",
            "team": "Cartao"
        }"""

        mockMvc.perform(
            post("/attendants")
                .contentType(MediaType.APPLICATION_JSON)
                .content(attBody)
        )
            .andExpect(status().isOk)

        // Try to claim when queue is empty
        mockMvc.perform(post("/attendants/att-003/claim"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.empty").value(true))
    }
}
