package com.pulse.api.risk.engine.rules;

import com.pulse.api.transaction.entity.TransactionEntity;
import com.pulse.api.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VelocityRuleTest {

    private final TransactionRepository repository = mock(TransactionRepository.class);

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-04T10:00:00Z"), ZoneOffset.UTC);

    private final VelocityRule rule = new VelocityRule(repository, clock);

    @Test
    void shouldNotTriggerWhenVelocityIsLow() {
        TransactionEntity transaction = mock(TransactionEntity.class);
        when(transaction.getAccountId()).thenReturn(UUID.randomUUID());
        when(repository.countByAccountIdAndCreatedAtGreaterThanEqual(any(UUID.class), any(Instant.class))).thenReturn(2L);
        var result = rule.evaluate(transaction);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldTriggerFiveMinuteVelocityRule() {
        TransactionEntity transaction = mock(TransactionEntity.class);
        when(transaction.getAccountId()).thenReturn(UUID.randomUUID());
        when(repository.countByAccountIdAndCreatedAtGreaterThanEqual(any(UUID.class), any(Instant.class))).thenReturn(5L, 5L);
        var result = rule.evaluate(transaction);
        assertTrue(result.isPresent());
        assertEquals(30, result.get().scoreContribution());
        assertEquals("HIGH_VELOCITY_5M", result.get().ruleCode());
    }

    @Test
    void shouldTriggerTenMinuteRuleWithHigherScore() {
        TransactionEntity transaction = mock(TransactionEntity.class);
        when(transaction.getAccountId()).thenReturn(UUID.randomUUID());
        when(repository.countByAccountIdAndCreatedAtGreaterThanEqual(any(UUID.class), any(Instant.class))).thenReturn(6L, 10L);
        var result = rule.evaluate(transaction);
        assertTrue(result.isPresent());
        assertEquals(50, result.get().scoreContribution());
        assertEquals("HIGH_VELOCITY_10M", result.get().ruleCode());
    }
}