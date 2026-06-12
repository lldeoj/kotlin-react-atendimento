package com.flowpay.controller

import com.flowpay.model.Request
import com.flowpay.service.DispatchService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

data class CreateRequestDTO(val user: String, val type: String, val info: String)

@RestController
@RequestMapping("/requests")
class RequestController(private val dispatchService: DispatchService) {

    @PostMapping
    fun create(@RequestBody dto: CreateRequestDTO): ResponseEntity<Map<String, String>> {
        val req = Request(user = dto.user, type = dto.type, info = dto.info)
        val saved = dispatchService.createRequest(req)
        return ResponseEntity.ok(mapOf("id" to saved.id))
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: String): ResponseEntity<Request> {
        val r = dispatchService.findRequest(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(r)
    }

    @PostMapping("/{id}/complete")
    fun complete(@PathVariable id: String, @RequestParam attendantId: String): ResponseEntity<Any> {
        val completed = dispatchService.completeRequest(id, attendantId) ?: return ResponseEntity.badRequest().body(mapOf("error" to "invalid request or attendant"))
        return ResponseEntity.ok(completed)
    }
}
