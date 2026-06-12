package com.flowpay.controller

import com.flowpay.model.Request
import com.flowpay.repository.AttendantRepository
import com.flowpay.repository.RequestRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Duration
import java.time.Instant

data class QueueItemDTO(val id: String, val user: String, val info: String, val createdAt: Instant)
data class AttendantDTO(val id: String, val name: String, val team: String, val capacity: Int, val currentLoad: Int, val status: String)
data class MetricsDTO(val queueSizes: Map<String, Int>, val attendantsLoad: Map<String, Int>, val avgWaitSeconds: Double)

@RestController
class MonitoringController(private val attendantRepo: AttendantRepository, private val requestRepo: RequestRepository) {

    @GetMapping("/attendants")
    fun listAttendants(): ResponseEntity<List<AttendantDTO>> {
        val list = attendantRepo.findAll().map { AttendantDTO(it.id, it.name, it.team, it.capacity, it.currentLoad, it.status) }
        return ResponseEntity.ok(list)
    }

    @GetMapping("/teams/{team}/queue")
    fun queueForTeam(@PathVariable team: String): ResponseEntity<List<QueueItemDTO>> {
        val items = requestRepo.findByStatusAndType("PENDING", team).map { QueueItemDTO(it.id, it.user, it.info, it.createdAt) }
        return ResponseEntity.ok(items)
    }

    @GetMapping("/metrics")
    fun metrics(): ResponseEntity<MetricsDTO> {
        val teams = listOf("Cartao", "Emprestimo", "Outros")
        val queueSizes = teams.associateWith { t -> requestRepo.findByStatusAndType("PENDING", t).size }
        val attendants = attendantRepo.findAll()
        val attendantsLoad = attendants.groupingBy { it.team }.fold(0) { acc, a -> acc + a.currentLoad }

        // avg wait time for pending requests (seconds)
        val pending = requestRepo.findByStatusAndType("PENDING", "Cartao") +
                requestRepo.findByStatusAndType("PENDING", "Emprestimo") +
                requestRepo.findByStatusAndType("PENDING", "Outros")
        val avgWait = if (pending.isEmpty()) 0.0 else pending.map { Duration.between(it.createdAt, Instant.now()).toSeconds().toDouble() }.average()

        return ResponseEntity.ok(MetricsDTO(queueSizes, attendantsLoad, avgWait))
    }
}
