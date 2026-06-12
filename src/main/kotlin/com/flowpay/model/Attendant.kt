package com.flowpay.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "attendants")
data class Attendant(
    @Id
    val id: String,
    val name: String,
    val team: String,
    val capacity: Int = 3,
    var currentLoad: Int = 0,
    var status: String = "ACTIVE",
    var lastSeen: Instant = Instant.now(),
)
