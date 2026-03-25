CREATE TABLE withdrawal_requests (
    id           VARCHAR(36)    NOT NULL PRIMARY KEY,
    contractor_id VARCHAR(36)   NOT NULL,
    amount        DOUBLE         NOT NULL,
    status        VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    reject_reason TEXT,
    created_at    DATETIME       NOT NULL,
    resolved_at   DATETIME,
    CONSTRAINT fk_wr_contractor FOREIGN KEY (contractor_id) REFERENCES users(id)
)   ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
