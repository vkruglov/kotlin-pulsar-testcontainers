package com.example.cardtx

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class CardTransactionApplication

fun main(args: Array<String>) {
    runApplication<CardTransactionApplication>(*args)
}
