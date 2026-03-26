package com.example.cardtx

import com.example.cardtx.consumer.LedgerConsumer
import com.example.cardtx.model.EventType
import com.example.cardtx.model.TransactionEvent
import com.example.cardtx.model.TransactionStatus
import com.example.cardtx.repository.LedgerRepository
import com.example.cardtx.repository.TransactionRepository
import com.example.cardtx.service.TransactionService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import java.math.BigDecimal
import java.time.Instant
import java.util.*

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfig::class)
abstract class IntegrationTestBase {

    @Autowired
    lateinit var transactionService: TransactionService

    @Autowired
    lateinit var ledgerConsumer: LedgerConsumer

    @Autowired
    lateinit var transactionRepository: TransactionRepository

    @Autowired
    lateinit var ledgerRepository: LedgerRepository


    fun createTestEvent(
        eventId: String = UUID.randomUUID().toString(),
        eventType: EventType = EventType.SETTLEMENT,
        amount: BigDecimal = BigDecimal("42.50"),
        merchantCategoryCode: String = "5411",
        userId: String = "user_${UUID.randomUUID().toString().take(8)}",
    ) = TransactionEvent(
        eventId = eventId,
        eventType = eventType,
        transactionId = "txn_${UUID.randomUUID()}",
        cardId = "card_abc123",
        userId = userId,
        merchantName = "Test Merchant",
        merchantCategoryCode = merchantCategoryCode,
        amount = amount,
        currency = "USD",
        status = TransactionStatus.COMPLETED,
        network = "VISA",
        timestamp = Instant.now(),
    )
}
