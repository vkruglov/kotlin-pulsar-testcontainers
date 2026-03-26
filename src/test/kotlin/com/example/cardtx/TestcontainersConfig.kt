package com.example.cardtx

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.containers.PulsarContainer
import org.testcontainers.utility.DockerImageName

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfig {

    @Bean
    @ServiceConnection
    fun postgres(): PostgreSQLContainer<*> = postgres

    @Bean
    @ServiceConnection
    fun pulsar(): PulsarContainer = pulsar

    companion object {
        private val postgres = PostgreSQLContainer("postgres:16-alpine").apply { start() }
        private val pulsar = PulsarContainer(DockerImageName.parse("apachepulsar/pulsar:4.0.2")).apply { start() }
    }
}
