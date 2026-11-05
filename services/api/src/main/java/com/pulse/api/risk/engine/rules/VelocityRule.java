package com.pulse.api.risk.engine.rules;

import com.pulse.api.risk.domain.RiskRuleResult;
import com.pulse.api.risk.engine.RiskRule;
import com.pulse.api.transaction.entity.TransactionEntity;
import com.pulse.api.transaction.repository.TransactionRepository;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Component
public class VelocityRule implements RiskRule {

    private final TransactionRepository transactionRepository;
    private final Clock clock;

    public VelocityRule(TransactionRepository transactionRepository, Clock clock) {
        this.transactionRepository = transactionRepository;
        this.clock = clock;
    }


    @Override
    public Optional<RiskRuleResult> evaluate(TransactionEntity transaction) {
        Instant now = clock.instant();

        Instant fiveMinutesAgo = now.minus(Duration.ofMinutes(5));
        Instant tenMinutesAgo = now.minus(Duration.ofMinutes(10));

        long transactionsInFiveMinutes = transactionRepository.countByAccountIdAndCreatedAtGreaterThanEqual(transaction.getAccountId(), fiveMinutesAgo);
        long transactionsInTenMinutes = transactionRepository.countByAccountIdAndCreatedAtGreaterThanEqual(transaction.getAccountId(), tenMinutesAgo);

        if (transactionsInTenMinutes >= 10) {
            return Optional.of(new RiskRuleResult("HIGH_VELOCITY_10M", "High Transaction Velocity", 50, "More than 10 transactions detected with in 10 Minutes"));
        }
        if (transactionsInFiveMinutes >= 5) {
            return Optional.of(new RiskRuleResult("HIGH_VELOCITY_5M", "High Transaction Velocity", 30, "More than 5 transactions detected with in 5 Minutes"));
        }

        return Optional.empty();
    }
}
