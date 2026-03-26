package com.example.cardtx.service

import com.example.cardtx.model.TransactionEntity
import com.example.cardtx.model.TransactionEvent
import com.example.cardtx.repository.TransactionRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

enum class ProcessingResult { ACCEPTED, DUPLICATE }

@Service
class TransactionService(
    private val transactionRepository: TransactionRepository,
    private val eventPublisher: ApplicationEventPublisher,
) {

    @Transactional
    fun processEvent(event: TransactionEvent): ProcessingResult {
        if (transactionRepository.existsByEventId(event.eventId)) {
            return ProcessingResult.DUPLICATE
        }

        // The database schema has a UNIQUE constraint on eventId.
        // Production code should handle a possible failure on concurrent insert.
        transactionRepository.save(event.toEntity())
        eventPublisher.publishEvent(TransactionAcceptedEvent(event))

        return ProcessingResult.ACCEPTED
    }

    private fun TransactionEvent.toEntity() = TransactionEntity(
        eventId = eventId,
        eventType = eventType,
        transactionId = transactionId,
        cardId = cardId,
        userId = userId,
        merchantName = merchantName,
        merchantCategoryCode = merchantCategoryCode,
        amount = amount,
        currency = currency,
        status = status,
        network = network,
        eventTimestamp = timestamp,
    )
}

data class TransactionAcceptedEvent(val transaction: TransactionEvent)
