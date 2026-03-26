package com.example.cardtx.repository

import com.example.cardtx.model.LedgerEntry
import org.springframework.data.jpa.repository.JpaRepository

interface LedgerRepository : JpaRepository<LedgerEntry, Long> {
    fun existsByEventId(eventId: String): Boolean
    fun findByEventId(eventId: String): List<LedgerEntry>
}
