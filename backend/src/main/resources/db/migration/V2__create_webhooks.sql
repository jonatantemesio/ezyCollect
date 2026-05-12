CREATE TABLE webhooks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    url VARCHAR(500) NOT NULL UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_triggered_at TIMESTAMP NULL
);

INSERT INTO webhooks (url, active) VALUES
('https://webhook.site/test-one', TRUE),
('https://webhook.site/test-two', FALSE);
