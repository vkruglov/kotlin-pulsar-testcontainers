package com.example.cardtx.service

import com.example.cardtx.config.PulsarConfig
import com.example.cardtx.model.TransactionEvent
import org.slf4j.LoggerFactory
import org.springframework.pulsar.core.PulsarTemplate
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

/**
 * A sample
 */
@Component
class PulsarPublisher(
    private val pulsarTemplate: PulsarTemplate<TransactionEvent>,
    private val pulsarPublishExecutor: ThreadPoolTaskExecutor,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onTransactionAccepted(event: TransactionAcceptedEvent) {
        pulsarPublishExecutor.execute {
            try {
                log.info("Publishing transaction {} to Pulsar", event.transaction.eventId)
                pulsarTemplate.send(PulsarConfig.CARD_TRANSACTIONS_TOPIC, event.transaction)
            } catch (e: Exception) {
                log.error("Failed to publish transaction {} to Pulsar", event.transaction.eventId, e)
            }
        }
    }
}
