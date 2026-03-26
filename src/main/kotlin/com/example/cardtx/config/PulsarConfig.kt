package com.example.cardtx.config

import org.apache.pulsar.client.api.DeadLetterPolicy
import org.apache.pulsar.client.api.SubscriptionType
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.pulsar.annotation.PulsarListenerConsumerBuilderCustomizer
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor

@ConfigurationProperties(prefix = "app.pulsar.publisher")
data class PulsarPublisherProperties(
    val corePoolSize: Int = 2,
    val maxPoolSize: Int = 4,
    val queueCapacity: Int = 100,
)

@ConfigurationProperties(prefix = "app.pulsar.dead-letter")
data class DeadLetterProperties(
    val maxRedeliverCount: Int = 3,
)

@Configuration
class PulsarConfig {

    companion object {
        const val CARD_TRANSACTIONS_TOPIC = "card-transactions"
        const val LEDGER_DLQ_TOPIC = "card-transactions-ledger-dlq"
        const val NOTIFICATION_DLQ_TOPIC = "card-transactions-notification-dlq"
    }

    @Bean
    fun pulsarPublishExecutor(props: PulsarPublisherProperties): ThreadPoolTaskExecutor =
        ThreadPoolTaskExecutor().apply {
            corePoolSize = props.corePoolSize
            maxPoolSize = props.maxPoolSize
            queueCapacity = props.queueCapacity
            setThreadNamePrefix("pulsar-pub-")
            initialize()
        }

    @Bean
    fun ledgerConsumerCustomizer(dlqProps: DeadLetterProperties): PulsarListenerConsumerBuilderCustomizer<*> =
        PulsarListenerConsumerBuilderCustomizer<Any> { builder ->
            builder
                .subscriptionType(SubscriptionType.Shared)
                .deadLetterPolicy(
                    DeadLetterPolicy.builder()
                        .maxRedeliverCount(dlqProps.maxRedeliverCount)
                        .deadLetterTopic(LEDGER_DLQ_TOPIC)
                        .build()
                )
        }

    @Bean
    fun notificationConsumerCustomizer(dlqProps: DeadLetterProperties): PulsarListenerConsumerBuilderCustomizer<*> =
        PulsarListenerConsumerBuilderCustomizer<Any> { builder ->
            builder
                .subscriptionType(SubscriptionType.Shared)
                .deadLetterPolicy(
                    DeadLetterPolicy.builder()
                        .maxRedeliverCount(dlqProps.maxRedeliverCount)
                        .deadLetterTopic(NOTIFICATION_DLQ_TOPIC)
                        .build()
                )
        }
}
