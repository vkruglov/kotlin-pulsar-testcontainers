package com.example.cardtx

import com.example.cardtx.model.EntryType
import com.example.cardtx.model.signedSum
import com.example.cardtx.service.ProcessingResult
import org.assertj.core.api.Assertions.assertThat
import org.awaitility.kotlin.atMost
import org.awaitility.kotlin.await
import org.awaitility.kotlin.untilAsserted
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Duration

class TransactionFlowIntegrationTest : IntegrationTestBase() {

    @Test
    fun `settlement event is saved and produces balanced ledger entries`() {
        val event = createTestEvent()

        val result = transactionService.processEvent(event)
        assertThat(result).isEqualTo(ProcessingResult.ACCEPTED)

        val saved = transactionRepository.findByEventId(event.eventId)
        assertThat(saved).isNotNull
        assertThat(saved!!.id).isGreaterThan(0)
        assertThat(saved.amount).isEqualByComparingTo(event.amount)

        await atMost Duration.ofSeconds(15) untilAsserted {
            val entries = ledgerRepository.findByEventId(event.eventId)
            assertThat(entries).hasSize(2)

            val credit = entries.single { it.entryType == EntryType.CREDIT }
            val debit = entries.single { it.entryType == EntryType.DEBIT }

            assertThat(credit.amountSats).isGreaterThan(0)
            assertThat(credit.ledgerTransactionId).isEqualTo(debit.ledgerTransactionId)
            assertThat(credit.accountId).startsWith("user:")
            assertThat(debit.accountId).isEqualTo("company:rewards_expense")
            assertThat(entries.signedSum()).isZero()
        }
    }

    @Test
    fun `restaurant settlement gets 5 percent reward rate`() {
        val event = createTestEvent(
            merchantCategoryCode = "5812",
            amount = BigDecimal("100.00"),
        )

        val result = transactionService.processEvent(event)
        assertThat(result).isEqualTo(ProcessingResult.ACCEPTED)

        await atMost Duration.ofSeconds(15) untilAsserted {
            val entries = ledgerRepository.findByEventId(event.eventId)
            assertThat(entries).hasSize(2)

            val credit = entries.single { it.entryType == EntryType.CREDIT }
            assertThat(credit.accountId).startsWith("user:")
            assertThat(credit.amountSats).isEqualTo(7463L)
        }
    }

    @Test
    fun `reward calculation is correct`() {
        val btcPrice = BigDecimal("67000.00")

        val rewardUsd = ledgerConsumer.calculateRewardUsd(BigDecimal("100.00"), 500)
        assertThat(rewardUsd).isEqualByComparingTo(BigDecimal("5.00"))

        val sats = ledgerConsumer.usdToSats(rewardUsd, btcPrice)
        assertThat(sats).isEqualTo(7463L)
    }
}
