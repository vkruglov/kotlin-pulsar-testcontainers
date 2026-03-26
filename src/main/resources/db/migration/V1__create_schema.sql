CREATE TABLE transactions
(
    id                     BIGSERIAL PRIMARY KEY,
    event_id               VARCHAR(255)   NOT NULL UNIQUE,
    event_type             VARCHAR(50)    NOT NULL,
    transaction_id         VARCHAR(255)   NOT NULL,
    card_id                VARCHAR(255)   NOT NULL,
    user_id                VARCHAR(255)   NOT NULL,
    merchant_name          VARCHAR(500)   NOT NULL,
    merchant_category_code VARCHAR(10)    NOT NULL,
    amount                 DECIMAL(19, 4) NOT NULL,
    currency               VARCHAR(3)     NOT NULL,
    status                 VARCHAR(50)    NOT NULL,
    network                VARCHAR(50)    NOT NULL,
    event_timestamp        TIMESTAMPTZ    NOT NULL,
    received_at            TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_transactions_user_id ON transactions (user_id);
CREATE INDEX idx_transactions_card_id ON transactions (card_id);

CREATE TABLE ledger_entries
(
    id                    BIGSERIAL PRIMARY KEY,
    ledger_transaction_id UUID           NOT NULL,
    account_id            VARCHAR(255)   NOT NULL,
    entry_type            VARCHAR(10)    NOT NULL,
    amount_usd            DECIMAL(19, 4) NOT NULL,
    amount_sats           BIGINT         NOT NULL,
    event_id              VARCHAR(255)   NOT NULL,
    description           VARCHAR(500)   NOT NULL,
    btc_price_usd         DECIMAL(19, 2),
    metadata              JSONB,
    created_at            TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_ledger_entries_event_id_entry_type ON ledger_entries (event_id, entry_type);
CREATE INDEX idx_ledger_entries_account_id ON ledger_entries (account_id);
CREATE INDEX idx_ledger_entries_ledger_tx_id ON ledger_entries (ledger_transaction_id);
