package com.flowpay.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant
import java.util.*

@Document(collection = "requests")
data class Request(
    @Id
    val id: String = UUID.randomUUID().toString(),
    val user: String,
    val type: String,
    val info: String,
    var status: String = "PENDING",
    var assignedTo: String? = null,
    val createdAt: Instant = Instant.now(),
    var updatedAt: Instant = Instant.now(),
)
