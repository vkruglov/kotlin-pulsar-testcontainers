package com.example.cardtx.model

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "transactions")
class TransactionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(unique = true, nullable = false)
    val eventId: String,

    @Enumerated(EnumType.STRING)
    val eventType: EventType,

    val transactionId: String,
    val cardId: String,
    val userId: String,
    val merchantName: String,
    val merchantCategoryCode: String,
    val amount: BigDecimal,
    val currency: String,

    @Enumerated(EnumType.STRING)
    val status: TransactionStatus,

    val network: String,
    val eventTimestamp: Instant,
    val receivedAt: Instant = Instant.now(),
)
