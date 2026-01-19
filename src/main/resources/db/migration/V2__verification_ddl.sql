CREATE TABLE verification
(
    verification_id UUID PRIMARY KEY,
    query           TEXT                     NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    source          third_party_source,
    result          JSONB                    NOT NULL
);

CREATE INDEX idx_verifications_created_at on verification (created_at);
CREATE INDEX idx_verifications_source on verification (source);
