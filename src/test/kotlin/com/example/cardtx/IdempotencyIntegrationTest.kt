package com.example.cardtx

import com.example.cardtx.service.ProcessingResult
import org.assertj.core.api.Assertions.assertThat
import org.awaitility.kotlin.atMost
import org.awaitility.kotlin.await
import org.awaitility.kotlin.untilAsserted
import org.junit.jupiter.api.Test
import java.time.Duration

class IdempotencyIntegrationTest : IntegrationTestBase() {

    @Test
    fun `duplicate event is rejected and not processed twice`() {
        val event = createTestEvent()

        // run
        val first = transactionService.processEvent(event)
        val second = transactionService.processEvent(event)

        // assert
        assertThat(first).isEqualTo(ProcessingResult.ACCEPTED)
        assertThat(second).isEqualTo(ProcessingResult.DUPLICATE)

        assertThat(transactionRepository.findByEventId(event.eventId)).isNotNull

        await atMost Duration.ofSeconds(15) untilAsserted {
            val entries = ledgerRepository.findByEventId(event.eventId)
            assertThat(entries).hasSize(2) // one debit + one credit
        }
    }
}
