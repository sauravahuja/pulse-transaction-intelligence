package com.pulse.api.risk.engine.rules;

import com.pulse.api.risk.domain.RiskRuleResult;
import com.pulse.api.risk.engine.RiskRule;
import com.pulse.api.transaction.entity.TransactionEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class HighAmountRule implements RiskRule {
    private static final BigDecimal MEDIUM_THRESHOLD = new BigDecimal(50000);
    private static final BigDecimal HIGH_THRESHOLD = new BigDecimal(100000);

    @Override
    public Optional<RiskRuleResult> evaluate(TransactionEntity transaction) {

        if (!"INR".equalsIgnoreCase(transaction.getCurrency())) {
            return Optional.empty();
        }

        BigDecimal amount = transaction.getAmount();

        if (amount.compareTo(HIGH_THRESHOLD) >= 0) {
            return Optional.of(new RiskRuleResult("HIGH_AMOUNT", "High Transaction Amount", 40, "Transaction amount is INR 100000 or above"));
        }
        if (amount.compareTo(MEDIUM_THRESHOLD) >= 0) {
            return Optional.of(new RiskRuleResult("MEDIUM_AMOUNT", "Elevated Transaction Amount", 25, "Transaction amount is between INR 50000 and 100000"));
        }
        return Optional.empty();
    }
}
