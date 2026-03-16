CREATE TABLE IF NOT EXISTS order_record (
    id BIGSERIAL PRIMARY KEY,
    order_id VARCHAR(128) NOT NULL UNIQUE,
    expected_transaction_id VARCHAR(128) NOT NULL,
    expected_amount BIGINT NOT NULL,
    expected_currency VARCHAR(8) NOT NULL,
    expected_status VARCHAR(32) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS ledger_entry (
    id BIGSERIAL PRIMARY KEY,
    order_id VARCHAR(128) NOT NULL,
    transaction_id VARCHAR(128) NOT NULL,
    ledger_status VARCHAR(32) NOT NULL,
    amount BIGINT NOT NULL,
    currency VARCHAR(8) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS audit_log (
    id BIGSERIAL PRIMARY KEY,
    provider_event_id VARCHAR(128) NOT NULL,
    order_id VARCHAR(128) NOT NULL,
    transaction_id VARCHAR(128) NOT NULL,
    decision VARCHAR(32) NOT NULL,
    reason TEXT NOT NULL,
    payload_json TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO order_record (order_id, expected_transaction_id, expected_amount, expected_currency, expected_status)
VALUES
    ('order-10001', 'txn_10001', 1499, 'USD', 'SUCCEEDED'),
    ('order-10002', 'txn_10002', 2599, 'USD', 'SUCCEEDED')
ON CONFLICT (order_id) DO NOTHING;

INSERT INTO ledger_entry (order_id, transaction_id, ledger_status, amount, currency)
VALUES
    ('order-10001', 'txn_10001', 'POSTED', 1499, 'USD'),
    ('order-10002', 'txn_10002', 'POSTED', 2599, 'USD');
