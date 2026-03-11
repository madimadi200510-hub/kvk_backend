ALTER TABLE payments
    ADD COLUMN tracking_id VARCHAR(255),
    ADD COLUMN paylink_uid VARCHAR(36) UNIQUE,
    ADD COLUMN currency VARCHAR(10) DEFAULT 'KZT',
    ADD COLUMN payment_url TEXT;
