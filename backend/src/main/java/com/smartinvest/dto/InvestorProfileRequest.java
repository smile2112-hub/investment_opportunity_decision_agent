package com.smartinvest.dto;

import com.smartinvest.model.RiskLevel;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

/** Minimal investor information used for the rule-based comparison. */
public class InvestorProfileRequest {

    @NotNull
    @Positive
    private BigDecimal investmentAmount;

    @NotNull
    private RiskLevel riskTolerance;

    @NotNull
    @Positive
    private Integer investmentHorizonMonths;

    public BigDecimal getInvestmentAmount() { return investmentAmount; }
    public void setInvestmentAmount(BigDecimal investmentAmount) {
        this.investmentAmount = investmentAmount;
    }

    public RiskLevel getRiskTolerance() { return riskTolerance; }
    public void setRiskTolerance(RiskLevel riskTolerance) {
        this.riskTolerance = riskTolerance;
    }

    public Integer getInvestmentHorizonMonths() { return investmentHorizonMonths; }
    public void setInvestmentHorizonMonths(Integer investmentHorizonMonths) {
        this.investmentHorizonMonths = investmentHorizonMonths;
    }

}
