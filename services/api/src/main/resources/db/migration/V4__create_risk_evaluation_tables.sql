CREATE TABLE risk_evaluations (
    id UUID PRIMARY KEY,

    transaction_id UUID NOT NULL,

    risk_score INTEGER NOT NULL,
    risk_level VARCHAR(20) NOT NULL,

    engine_version VARCHAR(30) NOT NULL,

    evaluated_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_risk_evaluations_transaction
        FOREIGN KEY (transaction_id)
        REFERENCES transactions(id),

    CONSTRAINT chk_risk_score
        CHECK (risk_score BETWEEN 0 AND 100),

    CONSTRAINT chk_risk_level
        CHECK (risk_level IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL'))
);

CREATE INDEX idx_risk_evaluations_transaction_id
    ON risk_evaluations(transaction_id);

CREATE INDEX idx_risk_evaluations_risk_level
    ON risk_evaluations(risk_level);

CREATE INDEX idx_risk_evaluations_evaluated_at
    ON risk_evaluations(evaluated_at);


CREATE TABLE risk_rule_hits (
    id UUID PRIMARY KEY,

    risk_evaluation_id UUID NOT NULL,

    rule_code VARCHAR(50) NOT NULL,
    rule_name VARCHAR(100) NOT NULL,

    score_contribution INTEGER NOT NULL,

    explanation VARCHAR(500) NOT NULL,

    CONSTRAINT fk_risk_rule_hits_evaluation
        FOREIGN KEY (risk_evaluation_id)
        REFERENCES risk_evaluations(id),

    CONSTRAINT chk_rule_score_contribution
        CHECK (score_contribution >= 0)
);

CREATE INDEX idx_risk_rule_hits_evaluation_id
    ON risk_rule_hits(risk_evaluation_id);

CREATE INDEX idx_risk_rule_hits_rule_code
    ON risk_rule_hits(rule_code);
