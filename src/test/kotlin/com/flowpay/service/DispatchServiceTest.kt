package com.flowpay.service

import com.flowpay.model.Attendant
import com.flowpay.model.Request
import com.flowpay.repository.AttendantRepository
import com.flowpay.repository.RequestRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.data.mongodb.core.FindAndModifyOptions
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig

import static org.junit.jupiter.api.Assertions.*
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.*

class DispatchServiceTest {
    private lateinit var dispatchService: DispatchService
    private lateinit var requestRepository: RequestRepository
    private lateinit var attendantRepository: AttendantRepository
    private lateinit var mongoTemplate: MongoTemplate
    private lateinit var rabbitTemplate: RabbitTemplate

    @BeforeEach
    fun setup() {
        requestRepository = mock(RequestRepository::class.java)
        attendantRepository = mock(AttendantRepository::class.java)
        mongoTemplate = mock(MongoTemplate::class.java)
        rabbitTemplate = mock(RabbitTemplate::class.java)
        
        dispatchService = DispatchService(requestRepository, attendantRepository, mongoTemplate, rabbitTemplate)
    }

    @Test
    fun testCreateRequest() {
        val req = Request(user = "joao", type = "Cartao", info = "problema")
        `when`(requestRepository.save(any())).thenReturn(req.copy(id = "test-id"))
        
        val result = dispatchService.createRequest(req)
        
        assertNotNull(result)
        assertEquals("joao", result.user)
        assertEquals("PENDING", result.status)
        verify(requestRepository).save(any())
        verify(rabbitTemplate).convertAndSend(any(String::class.java), any())
    }

    @Test
    fun testFindRequest() {
        val req = Request(id = "id-1", user = "maria", type = "Emprestimo", info = "info")
        `when`(requestRepository.findById("id-1")).thenReturn(java.util.Optional.of(req))
        
        val result = dispatchService.findRequest("id-1")
        
        assertNotNull(result)
        assertEquals("maria", result?.user)
    }

    @Test
    fun testFindRequestNotFound() {
        `when`(requestRepository.findById("invalid-id")).thenReturn(java.util.Optional.empty())
        
        val result = dispatchService.findRequest("invalid-id")
        
        assertNull(result)
    }

    @Test
    fun testClaimNextWhenAttendantAtCapacity() {
        // Attendant at capacity (currentLoad >= 3) should not claim
        `when`(mongoTemplate.findAndModify(any(Query::class.java), any(Update::class.java), any(FindAndModifyOptions::class.java), eq(Attendant::class.java)))
            .thenReturn(null)
        
        val result = dispatchService.claimNext("att-full")
        
        assertNull(result)
        verify(mongoTemplate).findAndModify(any(Query::class.java), any(Update::class.java), any(FindAndModifyOptions::class.java), eq(Attendant::class.java))
    }

    @Test
    fun testCompleteRequest() {
        val req = Request(id = "req-1", user = "test", type = "Cartao", info = "info", status = "ASSIGNED", assignedTo = "att-1")
        `when`(requestRepository.findById("req-1")).thenReturn(java.util.Optional.of(req))
        `when`(requestRepository.save(any())).thenReturn(req.copy(status = "COMPLETED"))
        
        val result = dispatchService.completeRequest("req-1", "att-1")
        
        assertNotNull(result)
        assertEquals("COMPLETED", result?.status)
        verify(requestRepository).findById("req-1")
        verify(requestRepository).save(any())
    }

    @Test
    fun testCompleteRequestWrongAttendant() {
        val req = Request(id = "req-1", user = "test", type = "Cartao", info = "info", status = "ASSIGNED", assignedTo = "att-1")
        `when`(requestRepository.findById("req-1")).thenReturn(java.util.Optional.of(req))
        
        val result = dispatchService.completeRequest("req-1", "att-wrong")
        
        assertNull(result)
    }
}
