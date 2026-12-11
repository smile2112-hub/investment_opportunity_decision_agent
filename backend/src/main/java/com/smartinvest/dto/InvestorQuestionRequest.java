package com.smartinvest.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/** A bounded question about the supplied opportunity data. */
public class InvestorQuestionRequest {

    @NotBlank
    @Size(max = 500)
    private String question;

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
}
