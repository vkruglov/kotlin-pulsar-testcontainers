# Card Transaction Processor

Bitcoin rewards calculation engine for card transactions, built with Kotlin, Spring Boot, Apache Pulsar, and PostgreSQL.

This is a simple PoC to demonstrate Testcontainers with Apache Pulsar.
The project may miss configuration needed to run the application outside the tests.

## Architecture

```
Webhook POST ──> WebhookController
                      │
                 TransactionService (@Transactional)
                  ├─ idempotency check (existsByEventId)
                  ├─ save to PostgreSQL
                  └─ publish Spring ApplicationEvent
                      │
                      │ (after DB commit)
                      v
                 PulsarPublisher (@TransactionalEventListener, async)
                  └─ send to Pulsar topic via thread pool
                      │
           ┌──────────┴──────────┐
           v                     v
     LedgerConsumer       NotificationConsumer
     (ledger-subscription) (notification-subscription)
           │                     │
     Calculate BTC rewards   Log notification
     Save LedgerEntry
```

**Webhook endpoint** emulates a receiver for card transaction events (Marqeta/Stripe-style) and persists them to
PostgreSQL.
Messages are sent to Pulsar in a decoupled way. Two independent consumers process the stream:

- **LedgerConsumer** — calculates Bitcoin rewards in satoshis based on spend amount and merchant category (MCC).
  Only processes settlement events for simplicity.
- **NotificationConsumer** — simulates sending user notifications for all transaction events.

## Tech Stack

- Kotlin 2.3 / Java 25
- Spring Boot 3.5
- Spring for Apache Pulsar 1.2
- PostgreSQL 16 with Flyway migrations
- Testcontainers + JUnit 5

## Running Tests

```bash
./gradlew test
```

Requires Docker. Testcontainers spins up PostgreSQL and Apache Pulsar automatically.

## Design Decisions

### Idempotency

The `eventId` from the payment processor serves as a deduplication key.
Both accepted and duplicate events return `200 OK` to avoid retries from payment processors.

Consumer-level idempotency is handled independently: `LedgerConsumer` checks `existsByEventId` before creating a ledger
entry.

### Separated Save and Publish

The DB save and Pulsar publish are deliberately **not** wrapped in a single transaction.

Instead, `TransactionService` saves to DB and publishes a Spring `ApplicationEvent`.
`PulsarPublisher` listens via `@TransactionalEventListener(AFTER_COMMIT)`, ensuring the Pulsar message is only sent
after the DB commit succeeds.

**Production improvement**:
A transactional outbox pattern (save an outbox record in the same DB transaction, then a separate process publishes to
Pulsar).

### Fan-out via Pulsar Subscriptions

A single `card-transactions` topic with separate subscription names per consumer.
Each subscription independently receives all messages.

### Bitcoin Rewards Calculation

Rewards are denominated in satoshis (smallest Bitcoin unit). Reward rates are expressed in basis points per merchant
category code (MCC):

| MCC  | Category    | Rate |
|------|-------------|------|
| 5411 | Grocery     | 3%   |
| 5812 | Restaurants | 5%   |
| 5541 | Gas         | 2%   |
| *    | Default     | 1.5% |

The BTC/USD price is simulated ($67,000) for simplicity. 