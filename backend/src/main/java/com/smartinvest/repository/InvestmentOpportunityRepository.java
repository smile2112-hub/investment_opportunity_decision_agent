package com.smartinvest.repository;

import com.smartinvest.model.InvestmentOpportunity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Supplies opportunity records from the PostgreSQL database. */
public interface InvestmentOpportunityRepository
        extends JpaRepository<InvestmentOpportunity, String> {
}
