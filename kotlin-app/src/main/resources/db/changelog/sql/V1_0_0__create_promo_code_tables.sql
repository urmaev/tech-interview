CREATE TABLE promo_code (
    id              UUID PRIMARY KEY,
    code            VARCHAR(64)              NOT NULL UNIQUE,
    category        VARCHAR(32)              NOT NULL,
    max_activations INT                      NOT NULL,
    activated_count INT                      NOT NULL DEFAULT 0,
    valid_until     TIMESTAMP WITH TIME ZONE NOT NULL,
    version         BIGINT                   NOT NULL DEFAULT 0,
    CHECK (activated_count <= max_activations)
);

CREATE TABLE promo_code_activation (
    id              UUID PRIMARY KEY,
    promo_code_id   UUID                     NOT NULL REFERENCES promo_code (id),
    client_id       UUID                     NOT NULL,
    idempotency_key VARCHAR(255)             NOT NULL UNIQUE,
    activated_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    event_state     VARCHAR(16)              NOT NULL,
    UNIQUE (promo_code_id, client_id)
);

CREATE INDEX idx_promo_code_activation_event_state ON promo_code_activation (event_state);
