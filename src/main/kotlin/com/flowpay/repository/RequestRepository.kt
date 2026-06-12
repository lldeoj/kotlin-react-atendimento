package com.flowpay.repository

import com.flowpay.model.Request
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface RequestRepository : MongoRepository<Request, String> {
    fun findByStatusAndType(status: String, type: String): List<Request>
}
