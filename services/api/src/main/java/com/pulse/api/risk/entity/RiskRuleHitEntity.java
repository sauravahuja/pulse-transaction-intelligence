
package com.pulse.api.risk.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "risk_rule_hits")
public class RiskRuleHitEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "risk_evaluation_id", nullable = false)
    private RiskEvaluationEntity riskEvaluation;

    @Column(name = "rule_code", nullable = false, length = 50)
    private String ruleCode;

    @Column(name = "rule_name", nullable = false, length = 100)
    private String ruleName;

    @Column(name = "score_contribution", nullable = false)
    private Integer scoreContribution;

    @Column(name = "explanation", nullable = false, length = 500)
    private String explanation;

    protected RiskRuleHitEntity() {}

    public RiskRuleHitEntity(
            RiskEvaluationEntity riskEvaluation,
            String ruleCode,
            String ruleName,
            Integer scoreContribution,
            String explanation) {

        this.riskEvaluation = riskEvaluation;
        this.ruleCode = ruleCode;
        this.ruleName = ruleName;
        this.scoreContribution = scoreContribution;
        this.explanation = explanation;
    }

    public UUID getId() {
        return id;
    }

    public RiskEvaluationEntity getRiskEvaluation() {
        return riskEvaluation;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public String getRuleName() {
        return ruleName;
    }

    public Integer getScoreContribution() {
        return scoreContribution;
    }

    public String getExplanation() {
        return explanation;
    }
}
