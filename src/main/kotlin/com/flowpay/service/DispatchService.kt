package com.flowpay.service

import com.flowpay.model.Attendant
import com.flowpay.model.Request
import com.flowpay.repository.AttendantRepository
import com.flowpay.repository.RequestRepository
import org.slf4j.LoggerFactory
import org.springframework.data.mongodb.core.FindAndModifyOptions
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class DispatchService(
    private val requestRepository: RequestRepository,
    private val attendantRepository: AttendantRepository,
    private val mongoTemplate: MongoTemplate,
    private val rabbitTemplate: RabbitTemplate,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun createRequest(r: Request): Request {
        val saved = requestRepository.save(r)
        val queue = when (r.type.lowercase()) {
            "cartao", "cartões", "cartoes" -> "queue.cartao"
            "emprestimo", "empréstimo" -> "queue.emprestimo"
            else -> "queue.outros"
        }
        rabbitTemplate.convertAndSend(queue, saved)
        return saved
    }

    fun findRequest(id: String): Request? = requestRepository.findById(id).orElse(null)

    // Attendant claims next available request for their team
    fun claimNext(attendantId: String): Request? {
        // atomically increment attendant currentLoad if < capacity
        val attQuery = Query.query(Criteria.where("id").`is`(attendantId).and("currentLoad").lt(3))
        val attUpdate = Update().inc("currentLoad", 1).set("lastSeen", Instant.now())
        val updatedAtt = mongoTemplate.findAndModify(attQuery, attUpdate, FindAndModifyOptions.options().returnNew(true), Attendant::class.java)
        if (updatedAtt == null) {
            return null
        }

        // find next pending request for attendant.team
        val reqQuery = Query.query(Criteria.where("status").`is`("PENDING").and("type").`is`(updatedAtt.team))
            .with(org.springframework.data.domain.Sort.by("createdAt"))
        val reqUpdate = Update().set("status", "ASSIGNED").set("assignedTo", updatedAtt.id).set("updatedAt", Instant.now())
        val assigned = mongoTemplate.findAndModify(reqQuery, reqUpdate, FindAndModifyOptions.options().returnNew(true), Request::class.java)

        if (assigned == null) {
            // rollback attendant load
            val rollback = Query.query(Criteria.where("id").`is`(attendantId))
            mongoTemplate.findAndModify(rollback, Update().inc("currentLoad", -1), FindAndModifyOptions.options().returnNew(true), Attendant::class.java)
            return null
        }

        log.info("Assigned request ${assigned.id} to attendant ${updatedAtt.id}")
        return assigned
    }

    fun completeRequest(requestId: String, attendantId: String) : Request? {
        val r = requestRepository.findById(requestId).orElse(null) ?: return null
        if (r.assignedTo != attendantId) return null
        r.status = "COMPLETED"
        r.updatedAt = Instant.now()
        val saved = requestRepository.save(r)

        // decrement attendant load
        val attQuery = Query.query(Criteria.where("id").`is`(attendantId))
        mongoTemplate.findAndModify(attQuery, Update().inc("currentLoad", -1), FindAndModifyOptions.options().returnNew(true), Attendant::class.java)
        return saved
    }
}
