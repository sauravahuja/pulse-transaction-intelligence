CREATE TABLE transaction_investigations (
    id UUID PRIMARY KEY,

    transaction_id UUID NOT NULL UNIQUE,

    investigation_status VARCHAR(30)
        NOT NULL DEFAULT 'OPEN',

    assigned_to VARCHAR(100),

    created_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_investigation_transaction
        FOREIGN KEY (transaction_id)
        REFERENCES transactions(id),

    CONSTRAINT chk_investigation_status
        CHECK (
            investigation_status IN (
                'OPEN',
                'UNDER_REVIEW',
                'CONFIRMED_FRAUD',
                'FALSE_POSITIVE',
                'CLOSED'
            )
        )
);

CREATE INDEX idx_investigation_status
    ON transaction_investigations(investigation_status);

CREATE INDEX idx_investigation_assigned_to
    ON transaction_investigations(assigned_to);

CREATE INDEX idx_investigation_created_at
    ON transaction_investigations(created_at);


CREATE TABLE investigation_history (
    id UUID PRIMARY KEY,

    investigation_id UUID NOT NULL,

    action VARCHAR(30) NOT NULL,

    previous_status VARCHAR(30),

    new_status VARCHAR(30),

    note TEXT,

    performed_by VARCHAR(100) NOT NULL,

    created_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_history_investigation
        FOREIGN KEY (investigation_id)
        REFERENCES transaction_investigations(id),

    CONSTRAINT chk_investigation_action
        CHECK (
            action IN (
                'CREATED',
                'STATUS_CHANGED',
                'NOTE_ADDED',
                'ASSIGNED'
            )
        )
);

CREATE INDEX idx_investigation_history_investigation_id
    ON investigation_history(investigation_id);

CREATE INDEX idx_investigation_history_created_at
    ON investigation_history(created_at);