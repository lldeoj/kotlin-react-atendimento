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
class RequestControllerIntegrationTest {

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
    fun testCreateRequest() {
        val requestBody = """{
            "user": "joao",
            "type": "Cartao",
            "info": "problema no cartao"
        }"""

        mockMvc.perform(
            post("/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").exists())
    }

    @Test
    fun testGetRequest() {
        // First create a request
        val createBody = """{
            "user": "maria",
            "type": "Emprestimo",
            "info": "solicitar emprestimo"
        }"""

        val createResult = mockMvc.perform(
            post("/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody)
        )
            .andExpect(status().isOk)
            .andReturn()

        val responseBody = createResult.response.contentAsString
        val id = responseBody.substringAfter("\"id\":\"").substringBefore("\"")

        // Then get the request
        mockMvc.perform(get("/requests/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.user").value("maria"))
            .andExpect(jsonPath("$.status").value("PENDING"))
    }

    @Test
    fun testCompleteRequest() {
        val createBody = """{
            "user": "ana",
            "type": "Outros",
            "info": "outro assunto"
        }"""

        val createResult = mockMvc.perform(
            post("/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody)
        )
            .andExpect(status().isOk)
            .andReturn()

        val responseBody = createResult.response.contentAsString
        val id = responseBody.substringAfter("\"id\":\"").substringBefore("\"")

        // Complete without attendant (should fail)
        mockMvc.perform(post("/requests/$id/complete?attendantId=fake-att"))
            .andExpect(status().isBadRequest)
    }
}
