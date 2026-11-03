ALTER TABLE transactions
    ADD COLUMN risk_level VARCHAR(20);

ALTER TABLE transactions
    ADD COLUMN ingestion_source VARCHAR(20)
    NOT NULL DEFAULT 'REST_API';