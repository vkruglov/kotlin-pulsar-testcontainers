package com.example.cardtx.model

enum class EventType {
    AUTHORIZATION,
    SETTLEMENT,
    REVERSAL,
    REFUND,
}

enum class TransactionStatus {
    PENDING,
    COMPLETED,
    DECLINED,
    REVERSED,
}

enum class EntryType {
    DEBIT,
    CREDIT,
}
