package com.pulse.api.risk.engine.rules;

import com.pulse.api.transaction.entity.TransactionEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HighAmountRuleTest {

    private final HighAmountRule rule = new HighAmountRule();

    private TransactionEntity transaction(
            String amount,
            String currency
    ) {
        TransactionEntity transaction = mock(TransactionEntity.class);

        when(transaction.getAmount()).thenReturn(new BigDecimal(amount));
        when(transaction.getCurrency()).thenReturn(currency);

        return transaction;
    }

    @Test
    void shouldNotTriggerBelow50000() {
        var result = rule.evaluate(transaction("49999.99", "INR"));

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldAdd25ForAmountOf50000() {
        var result = rule.evaluate(transaction("50000", "INR"));

        assertTrue(result.isPresent());
        assertEquals(25, result.get().scoreContribution());
    }

    @Test
    void shouldAdd25Below100000() {
        var result = rule.evaluate(transaction("99999.99", "INR"));

        assertTrue(result.isPresent());
        assertEquals(25, result.get().scoreContribution());
    }

    @Test
    void shouldAdd40ForAmountOf100000() {
        var result = rule.evaluate(transaction("100000", "INR"));

        assertTrue(result.isPresent());
        assertEquals(40, result.get().scoreContribution());
    }

    @Test
    void shouldNotTriggerForNonInrCurrency() {
        var result = rule.evaluate(transaction("150000", "USD"));

        assertTrue(result.isEmpty());
    }
}