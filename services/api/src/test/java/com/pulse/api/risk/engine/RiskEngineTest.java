package com.pulse.api.risk.engine;

import com.pulse.api.risk.domain.RiskRuleResult;
import com.pulse.api.transaction.domain.RiskLevel;
import com.pulse.api.transaction.entity.TransactionEntity;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RiskEngineTest {

    private final TransactionEntity transaction = mock(TransactionEntity.class);

    private RiskRule ruleWithScore(int score) {
        return ignored -> Optional.of(new RiskRuleResult("TEST_RULE", "Test Rule", score, "Test explanation"));
    }

    @Test
    void shouldReturnLowRiskWhenNoRulesAreTriggered() {
        RiskEngine engine = new RiskEngine(List.of());
        var result = engine.evaluate(transaction);
        assertEquals(0, result.riskScore());
        assertEquals(RiskLevel.LOW, result.riskLevel());
        assertTrue(result.triggeredRules().isEmpty());
    }

    @Test
    void shouldReturnMediumRisk() {
        RiskEngine engine = new RiskEngine(List.of(ruleWithScore(25)));

        var result = engine.evaluate(transaction);

        assertEquals(25, result.riskScore());
        assertEquals(RiskLevel.MEDIUM, result.riskLevel());
    }

    @Test
    void shouldReturnHighRisk() {
        RiskEngine engine = new RiskEngine(List.of(ruleWithScore(50)));
        var result = engine.evaluate(transaction);
        assertEquals(50, result.riskScore());
        assertEquals(RiskLevel.HIGH, result.riskLevel());
    }

    @Test
    void shouldReturnCriticalRisk() {
        RiskEngine engine = new RiskEngine(List.of(ruleWithScore(75)));
        var result = engine.evaluate(transaction);
        assertEquals(75, result.riskScore());
        assertEquals(RiskLevel.CRITICAL, result.riskLevel());
    }

    @Test
    void shouldCapRiskScoreAt100() {
        RiskEngine engine = new RiskEngine(List.of(ruleWithScore(60), ruleWithScore(50)));
        var result = engine.evaluate(transaction);
        assertEquals(100, result.riskScore());
        assertEquals(RiskLevel.CRITICAL, result.riskLevel());
        assertEquals(2, result.triggeredRules().size());
    }
}