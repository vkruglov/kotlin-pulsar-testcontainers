package com.example.cardtx.consumer

import com.example.cardtx.config.PulsarConfig
import com.example.cardtx.model.*
import com.example.cardtx.repository.LedgerRepository
import org.slf4j.LoggerFactory
import org.springframework.pulsar.annotation.PulsarListener
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.*

@Component
class LedgerConsumer(
    private val ledgerRepository: LedgerRepository,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    @PulsarListener(
        topics = [PulsarConfig.CARD_TRANSACTIONS_TOPIC],
        subscriptionName = "ledger-subscription",
        consumerCustomizer = "ledgerConsumerCustomizer",
        properties = ["subscriptionInitialPosition=Earliest"],
    )
    fun onTransaction(event: TransactionEvent) {
        if (event.eventType != EventType.SETTLEMENT) {
            log.debug("Skipping non-settlement event {}", event.eventId)
            return
        }

        if (ledgerRepository.existsByEventId(event.eventId)) {
            log.info("Ledger entries already exist for event {}", event.eventId)
            return
        }

        val rewardRateBps = determineRewardRate(event.merchantCategoryCode)
        val btcPriceUsd = getCurrentBtcPrice()
        val rewardUsd = calculateRewardUsd(event.amount, rewardRateBps)
        val rewardSats = usdToSats(rewardUsd, btcPriceUsd)
        val ledgerTxId = UUID.randomUUID()

        val rewardMetadata = mapOf<String, Any>(
            "sourceAmountUsd" to event.amount,
            "rewardRateBps" to rewardRateBps,
            "merchantCategoryCode" to event.merchantCategoryCode,
        )

        val entries = listOf(
            LedgerEntry(
                ledgerTransactionId = ledgerTxId,
                accountId = "user:${event.userId}:btc_rewards",
                entryType = EntryType.CREDIT,
                amountUsd = rewardUsd,
                amountSats = rewardSats,
                eventId = event.eventId,
                description = "BTC reward for ${event.merchantName}",
                btcPriceUsd = btcPriceUsd,
                metadata = rewardMetadata,
            ),
            LedgerEntry(
                ledgerTransactionId = ledgerTxId,
                accountId = "company:rewards_expense",
                entryType = EntryType.DEBIT,
                amountUsd = rewardUsd,
                amountSats = rewardSats,
                eventId = event.eventId,
                description = "Reward expense for user ${event.userId} at ${event.merchantName}",
                btcPriceUsd = btcPriceUsd,
                metadata = rewardMetadata,
            ),
        )

        require(entries.signedSum() == 0L) { "Ledger entries must sum to zero, got ${entries.signedSum()}" }

        ledgerRepository.saveAll(entries)

        log.info(
            "Ledger entries created: user={}, reward={} sats ({}bps), txId={}",
            event.userId, rewardSats, rewardRateBps, ledgerTxId,
        )
    }

    internal fun determineRewardRate(mcc: String): Int = when (mcc) {
        "5411" -> 300   // Grocery: 3%
        "5812" -> 500   // Restaurants: 5%
        "5541" -> 200   // Gas stations: 2%
        else -> 150     // Default: 1.5%
    }

    internal fun calculateRewardUsd(amount: BigDecimal, rateBps: Int): BigDecimal =
        amount.multiply(BigDecimal(rateBps)).divide(BigDecimal(10_000), 8, RoundingMode.HALF_UP)

    internal fun usdToSats(usd: BigDecimal, btcPrice: BigDecimal): Long =
        usd.divide(btcPrice, 8, RoundingMode.HALF_UP)
            .multiply(BigDecimal(100_000_000))
            .toLong()

    private fun getCurrentBtcPrice(): BigDecimal = BigDecimal("67000.00") // mock for sample
}
