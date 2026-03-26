package com.example.cardtx.model

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.math.BigDecimal
import java.time.Instant
import java.util.*

@Entity
@Table(name = "ledger_entries")
class LedgerEntry(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val ledgerTransactionId: UUID,

    @Column(nullable = false)
    val accountId: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val entryType: EntryType,

    @Column(nullable = false)
    val amountUsd: BigDecimal,

    @Column(nullable = false)
    val amountSats: Long,

    @Column(nullable = false)
    val eventId: String,

    @Column(nullable = false)
    val description: String,

    val btcPriceUsd: BigDecimal? = null,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    val metadata: Map<String, Any>? = null,

    val createdAt: Instant = Instant.now(),
)

fun List<LedgerEntry>.signedSum(): Long = sumOf { entry ->
    when (entry.entryType) {
        EntryType.CREDIT -> entry.amountSats
        EntryType.DEBIT -> -entry.amountSats
    }
}
