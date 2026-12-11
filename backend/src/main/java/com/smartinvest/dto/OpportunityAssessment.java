package com.smartinvest.dto;

import com.smartinvest.model.InvestmentOpportunity;
import java.util.List;

/** Explanation and action limits for one opportunity. */
public class OpportunityAssessment {

    private InvestmentOpportunity opportunity;
    private String label;
    private Integer score;
    private Integer unitsWithinBudget;
    private List<String> reasons;
    private List<String> warnings;

    public OpportunityAssessment(InvestmentOpportunity opportunity, String label,
                                 Integer score, Integer unitsWithinBudget,
                                 List<String> reasons, List<String> warnings) {
        this.opportunity = opportunity;
        this.label = label;
        this.score = score;
        this.unitsWithinBudget = unitsWithinBudget;
        this.reasons = reasons;
        this.warnings = warnings;
    }

    public InvestmentOpportunity getOpportunity() { return opportunity; }
    public String getLabel() { return label; }
    public Integer getScore() { return score; }
    public Integer getUnitsWithinBudget() { return unitsWithinBudget; }
    public List<String> getReasons() { return reasons; }
    public List<String> getWarnings() { return warnings; }
}
