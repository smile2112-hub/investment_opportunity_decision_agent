package com.smartinvest.service;

import com.smartinvest.dto.AdviceResponse;
import com.smartinvest.dto.InvestorProfileRequest;
import com.smartinvest.dto.OpportunityAssessment;
import com.smartinvest.model.InvestmentOpportunity;
import com.smartinvest.model.RiskLevel;
import com.smartinvest.repository.InvestmentOpportunityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvestmentAgentServiceTest {

    @Mock
    private InvestmentOpportunityRepository repository;

    private InvestmentAgentService service;

    @BeforeEach
    void setUp() {
        service = new InvestmentAgentService(repository);
        when(repository.findAll()).thenReturn(Arrays.asList(
                new InvestmentOpportunity("OPP-101", "Bengaluru Cold Storage Fund",
                        new BigDecimal("25000"), 40, "9-11",
                        RiskLevel.LOW, 24,
                        "Units can be sold back only after the lock-in, subject to buyer availability."),
                new InvestmentOpportunity("OPP-102", "Vintage Whisky Cask Pool",
                        new BigDecimal("50000"), 3, "12-16",
                        RiskLevel.MEDIUM, 60, "No early exit."),
                new InvestmentOpportunity("OPP-103", "Indie Film Slate 2027",
                        new BigDecimal("10000"), 500, "0-30",
                        RiskLevel.HIGH, 36, "Capital can be lost.")
        ));
    }

    private InvestorProfileRequest profile(RiskLevel risk, int horizon, int amount) {
        InvestorProfileRequest profile = new InvestorProfileRequest();
        profile.setInvestmentAmount(new BigDecimal(amount));
        profile.setRiskTolerance(risk);
        profile.setInvestmentHorizonMonths(horizon);
        return profile;
    }

    @Test
    void lowRiskShortBudgetProfileMatchesOnlyColdStorage() {
        AdviceResponse response = service.assess(profile(RiskLevel.LOW, 24, 50000));
        OpportunityAssessment coldStorage = find(response, "OPP-101");
        assertEquals("POTENTIAL FIT", coldStorage.getLabel());
        assertTrue(coldStorage.getUnitsWithinBudget() >= 2);
        assertEquals("NOT MATCHED", find(response, "OPP-102").getLabel());
        assertEquals("NOT MATCHED", find(response, "OPP-103").getLabel());
    }

    @Test
    void mediumRiskProfileDoesNotMatchHighRiskFilm() {
        AdviceResponse response = service.assess(profile(RiskLevel.MEDIUM, 36, 100000));
        assertEquals("NOT MATCHED", find(response, "OPP-103").getLabel());
    }

    @Test
    void horizonShorterThanLockInPreventsMatch() {
        AdviceResponse response = service.assess(profile(RiskLevel.HIGH, 12, 100000));
        assertEquals("NOT MATCHED", find(response, "OPP-101").getLabel());
        assertEquals("NOT MATCHED", find(response, "OPP-102").getLabel());
        assertEquals("NOT MATCHED", find(response, "OPP-103").getLabel());
    }

    @Test
    void budgetBelowUnitPriceReturnsZeroAffordableUnits() {
        AdviceResponse response = service.assess(profile(RiskLevel.HIGH, 36, 5000));
        assertEquals(0, find(response, "OPP-101").getUnitsWithinBudget());
    }

    @Test
    void unitsWithinBudgetNeverExceedUnitsLeft() {
        AdviceResponse response = service.assess(profile(RiskLevel.HIGH, 60, 1000000));
        assertEquals(3, find(response, "OPP-102").getUnitsWithinBudget());
    }

    @Test
    void highRiskWarningIsAlwaysPresent() {
        AdviceResponse response = service.assess(profile(RiskLevel.HIGH, 60, 100000));
        assertTrue(find(response, "OPP-103").getWarnings().stream()
                .anyMatch(warning -> warning.contains("Capital can be lost")));
    }

    @Test
    void responseContainsSafetyDisclaimerAndQuestions() {
        AdviceResponse response = service.assess(profile(RiskLevel.LOW, 24, 50000));
        assertTrue(response.getDisclaimer().contains("Educational decision support"));
        assertFalse(response.getQuestionsToConsider().isEmpty());
    }

    @Test
    void assistantReturnsExactExitTermsForMentionedOpportunity() {
        String answer = service.answer("What happens if I want out of OPP-101?").getAnswer();
        assertTrue(answer.contains("Units can be sold back only after the lock-in"));
        assertFalse(answer.contains("No early exit."));
    }

    @Test
    void assistantUnderstandsNaturalExitQuestion() {
        String answer = service.answer("What happens if I want out?").getAnswer();
        assertTrue(answer.contains("Units can be sold back only after the lock-in"));
    }

    @Test
    void assistantDoesNotGivePersonalizedBuyAdvice() {
        String answer = service.answer("Should I buy OPP-103?").getAnswer();
        assertTrue(answer.contains("can't decide whether you should invest"));
    }

    @Test
    void assistantExplainsThatReturnsAreNotGuaranteed() {
        String answer = service.answer("What is the expected return for OPP-103?").getAnswer();
        assertTrue(answer.contains("0-30% (not guaranteed)"));
        assertTrue(answer.contains("Capital may be lost"));
    }

    private OpportunityAssessment find(AdviceResponse response, String id) {
        return response.getAssessments().stream()
                .filter(item -> item.getOpportunity().getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing opportunity " + id));
    }
}
