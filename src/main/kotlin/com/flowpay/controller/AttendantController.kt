package com.flowpay.controller

import com.flowpay.model.Attendant
import com.flowpay.repository.AttendantRepository
import com.flowpay.service.DispatchService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

data class RegisterAttendantDTO(val id: String, val name: String, val team: String)

@RestController
@RequestMapping("/attendants")
class AttendantController(private val attendantRepo: AttendantRepository, private val dispatchService: DispatchService) {

    @PostMapping
    fun register(@RequestBody dto: RegisterAttendantDTO): ResponseEntity<Attendant> {
        val a = Attendant(id = dto.id, name = dto.name, team = dto.team)
        val saved = attendantRepo.save(a)
        return ResponseEntity.ok(saved)
    }

    @PutMapping("/{id}/status")
    fun updateStatus(@PathVariable id: String, @RequestParam status: String): ResponseEntity<Any> {
        val att = attendantRepo.findById(id).orElse(null) ?: return ResponseEntity.notFound().build()
        att.status = status
        attendantRepo.save(att)
        return ResponseEntity.ok(att)
    }

    @PostMapping("/{id}/claim")
    fun claim(@PathVariable id: String): ResponseEntity<Any> {
        val req = dispatchService.claimNext(id)
        return if (req == null) ResponseEntity.ok(mapOf("empty" to true)) else ResponseEntity.ok(mapOf("request" to req))
    }
}
