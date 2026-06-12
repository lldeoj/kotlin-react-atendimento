package com.flowpay.repository

import com.flowpay.model.Attendant
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface AttendantRepository : MongoRepository<Attendant, String>
