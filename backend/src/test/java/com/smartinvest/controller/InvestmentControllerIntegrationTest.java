package com.smartinvest.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InvestmentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listOpportunitiesReturnsSeededData() throws Exception {
        mockMvc.perform(get("/api/opportunities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void adviceReturnsAssessments() throws Exception {
        String body = "{"
                + "\"investmentAmount\":50000,"
                + "\"riskTolerance\":\"MEDIUM\","
                + "\"investmentHorizonMonths\":36"
                + "}";

        mockMvc.perform(post("/api/advice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assessments.length()").value(3))
                .andExpect(jsonPath("$.assessments[0].unitsWithinBudget").exists())
                .andExpect(jsonPath("$.disclaimer").exists());
    }

    @Test
    void adviceRejectsMissingRiskTolerance() throws Exception {
        String body = "{"
                + "\"age\":32,"
                + "\"investmentAmount\":50000,"
                + "\"investmentHorizonMonths\":36"
                + "}";

        mockMvc.perform(post("/api/advice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adviceRejectsMissingBudgetAndHorizon() throws Exception {
        mockMvc.perform(post("/api/advice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"riskTolerance\":\"LOW\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adviceRejectsNegativeInvestmentAmount() throws Exception {
        String body = "{"
                + "\"age\":32,"
                + "\"investmentAmount\":-1,"
                + "\"riskTolerance\":\"LOW\","
                + "\"investmentHorizonMonths\":36"
                + "}";

        mockMvc.perform(post("/api/advice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void assistantAnswersQuestionsFromOpportunityData() throws Exception {
        mockMvc.perform(post("/api/assistant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"What is the exit for OPP-102?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value(
                        org.hamcrest.Matchers.containsString("No early exit.")))
                .andExpect(jsonPath("$.disclaimer").exists());
    }

    @Test
    void assistantRejectsBlankQuestion() throws Exception {
        mockMvc.perform(post("/api/assistant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }
}
