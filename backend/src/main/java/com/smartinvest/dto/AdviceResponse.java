package com.smartinvest.dto;

import java.util.List;

/** Complete, explainable response returned to the investor. */
public class AdviceResponse {

    private String summary;
    private List<OpportunityAssessment> assessments;
    private List<String> questionsToConsider;
    private String disclaimer;

    public AdviceResponse(String summary, List<OpportunityAssessment> assessments,
                          List<String> questionsToConsider, String disclaimer) {
        this.summary = summary;
        this.assessments = assessments;
        this.questionsToConsider = questionsToConsider;
        this.disclaimer = disclaimer;
    }

    public String getSummary() { return summary; }
    public List<OpportunityAssessment> getAssessments() { return assessments; }
    public List<String> getQuestionsToConsider() { return questionsToConsider; }
    public String getDisclaimer() { return disclaimer; }
}
