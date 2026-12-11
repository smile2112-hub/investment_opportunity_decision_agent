package com.smartinvest.dto;

/** A factual response with an explicit boundary against personalized advice. */
public class InvestorAnswerResponse {

    private String answer;
    private String disclaimer;

    public InvestorAnswerResponse(String answer, String disclaimer) {
        this.answer = answer;
        this.disclaimer = disclaimer;
    }

    public String getAnswer() { return answer; }
    public String getDisclaimer() { return disclaimer; }
}
