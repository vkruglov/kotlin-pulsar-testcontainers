package com.example.cardtx.repository

import com.example.cardtx.model.TransactionEntity
import org.springframework.data.jpa.repository.JpaRepository

interface TransactionRepository : JpaRepository<TransactionEntity, Long> {
    fun existsByEventId(eventId: String): Boolean
    fun findByEventId(eventId: String): TransactionEntity?
}
