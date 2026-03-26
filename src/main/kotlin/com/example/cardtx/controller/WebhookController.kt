package com.example.cardtx.controller

import com.example.cardtx.model.TransactionEvent
import com.example.cardtx.service.ProcessingResult
import com.example.cardtx.service.TransactionService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/webhooks")
class WebhookController(
    private val transactionService: TransactionService,
) {

    @PostMapping("/transactions")
    fun handleTransaction(@RequestBody event: TransactionEvent): ResponseEntity<WebhookResponse> {
        val result = transactionService.processEvent(event)
        val status = when (result) {
            ProcessingResult.ACCEPTED -> "accepted"
            ProcessingResult.DUPLICATE -> "duplicate"
        }
        return ResponseEntity.ok(WebhookResponse(status = status, eventId = event.eventId))
    }
}

data class WebhookResponse(val status: String, val eventId: String)
