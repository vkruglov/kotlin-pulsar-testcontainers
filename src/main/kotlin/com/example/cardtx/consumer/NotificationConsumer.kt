package com.example.cardtx.consumer

import com.example.cardtx.config.PulsarConfig
import com.example.cardtx.model.TransactionEvent
import org.slf4j.LoggerFactory
import org.springframework.pulsar.annotation.PulsarListener
import org.springframework.stereotype.Component

@Component
class NotificationConsumer {
    private val log = LoggerFactory.getLogger(javaClass)

    @PulsarListener(
        topics = [PulsarConfig.CARD_TRANSACTIONS_TOPIC],
        subscriptionName = "notification-subscription",
        consumerCustomizer = "notificationConsumerCustomizer",
        properties = ["subscriptionInitialPosition=Earliest"],
    )
    fun onTransaction(event: TransactionEvent) {
        log.info(
            "Notification: {} of {} {} at {} for user {}",
            event.eventType, event.amount, event.currency, event.merchantName, event.userId,
        )
    }
}
