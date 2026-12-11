package com.smartinvest.config;

import com.smartinvest.model.InvestmentOpportunity;
import com.smartinvest.model.RiskLevel;
import com.smartinvest.repository.InvestmentOpportunityRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Loads the supplied fictional opportunities when the database is empty. */
@Component
public class DataSeeder implements ApplicationRunner {

    private final InvestmentOpportunityRepository repository;

    public DataSeeder(InvestmentOpportunityRepository repository) {
        this.repository = repository;
    }

    /** Seeds sample records once, preserving any database changes between runs. */
    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(new InvestmentOpportunity(
                "OPP-101", "Bengaluru Cold Storage Fund",
                new BigDecimal("25000"), 40, "9-11",
                RiskLevel.LOW, 24,
                "Units can be sold back only after the lock-in, subject to buyer availability."));
        repository.save(new InvestmentOpportunity(
                "OPP-102", "Vintage Whisky Cask Pool",
                new BigDecimal("50000"), 3, "12-16",
                RiskLevel.MEDIUM, 60,
                "No early exit."));
        repository.save(new InvestmentOpportunity(
                "OPP-103", "Indie Film Slate 2027",
                new BigDecimal("10000"), 500, "0-30",
                RiskLevel.HIGH, 36,
                "Returns depend on box office. Capital can be lost."));
    }
}
