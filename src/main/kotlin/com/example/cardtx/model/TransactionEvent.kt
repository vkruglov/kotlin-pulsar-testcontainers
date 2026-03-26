package com.example.cardtx.model

import org.apache.pulsar.common.schema.SchemaType
import org.springframework.pulsar.annotation.PulsarMessage
import java.math.BigDecimal
import java.time.Instant

@PulsarMessage(schemaType = SchemaType.JSON)
data class TransactionEvent(
    val eventId: String,
    val eventType: EventType,
    val transactionId: String,
    val cardId: String,
    val userId: String,
    val merchantName: String,
    val merchantCategoryCode: String,
    val amount: BigDecimal,
    val currency: String,
    val status: TransactionStatus,
    val network: String,
    val timestamp: Instant,
)
