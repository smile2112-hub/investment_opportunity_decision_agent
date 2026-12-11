package com.smartinvest.service;

import com.smartinvest.dto.AdviceResponse;
import com.smartinvest.dto.InvestorAnswerResponse;
import com.smartinvest.dto.InvestorProfileRequest;
import com.smartinvest.dto.OpportunityAssessment;
import com.smartinvest.model.InvestmentOpportunity;
import com.smartinvest.model.RiskLevel;
import com.smartinvest.repository.InvestmentOpportunityRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Applies transparent budget, horizon, and risk checks to investment opportunities. */
@Service
public class InvestmentAgentService {

    private final InvestmentOpportunityRepository repository;

    public InvestmentAgentService(InvestmentOpportunityRepository repository) {
        this.repository = repository;
    }

    /**
     * Assesses every opportunity for the investor.
     * It only suggests options that fit risk tolerance, horizon, funds, and availability.
     */
    public AdviceResponse assess(InvestorProfileRequest profile) {
        List<OpportunityAssessment> assessments = new ArrayList<>();

        // Evaluate one opportunity at a time so every output remains explainable.
        for (InvestmentOpportunity opportunity : repository.findAll()) {
            assessments.add(evaluate(profile, opportunity));
        }

        // Rank the strongest match first while preserving all results for disclosure.
        Collections.sort(assessments,
                Comparator.comparing(OpportunityAssessment::getScore).reversed());

        String summary = buildSummary(assessments);
        List<String> questions = Arrays.asList(
                "Could you cover this investment without the invested capital?",
                "Have you checked taxes, fees, and the documents for this opportunity?",
                "Can you remain invested for the full lock-in period?",
                "Are you comfortable losing the invested capital?"
        );
        String disclaimer =
                "Educational decision support only. Returns are estimates, not guarantees. "
                        + "Verify documents and seek independent licensed advice before investing.";

        return new AdviceResponse(summary, assessments, questions, disclaimer);
    }

    /**
     * Answers common opportunity questions from stored facts without inferring missing details.
     * The response is intentionally rule-based and never gives a buy/sell recommendation.
     */
    public InvestorAnswerResponse answer(String question) {
        String normalized = question.toLowerCase(Locale.ROOT);
        List<InvestmentOpportunity> opportunities = repository.findAll();
        InvestmentOpportunity mentioned = findMentionedOpportunity(normalized, opportunities);

        if (asksForPersonalizedAdvice(normalized)) {
            return new InvestorAnswerResponse(
                    "I can't decide whether you should invest or tell you what to buy. "
                            + "I can explain the listed risks, costs, lock-ins, and exit terms "
                            + "so you can compare them.",
                    "Educational information only; this is not personalized financial advice.");
        }

        if (containsAny(normalized, "compare", "difference", "different")) {
            return answerComparison(opportunities);
        }

        List<InvestmentOpportunity> relevant = mentioned == null
                ? opportunities : Collections.singletonList(mentioned);
        String answer;
        if (containsAny(normalized, "exit", "sell", "withdraw", "liquid", "want out",
                "get out", "cash out", "get my money back")) {
            answer = describe(relevant, "Exit terms: ",
                    InvestmentOpportunity::getExit);
        } else if (containsAny(normalized, "return", "profit", "yield")) {
            answer = describe(relevant, "Listed estimated return: ",
                    opportunity -> opportunity.getExpectedReturnPercent() + "% (not guaranteed). "
                            + "Capital may be lost, especially for high-risk opportunities.");
        } else if (containsAny(normalized, "risk", "safe", "safety", "secure")) {
            answer = describe(relevant, "Listed risk: ",
                    opportunity -> opportunity.getRisk()
                            + ". A risk label does not guarantee safety or a return.");
        } else if (containsAny(normalized, "lock-in", "lock in", "lockin", "time")) {
            answer = describe(relevant, "Lock-in: ",
                    opportunity -> opportunity.getLockInMonths()
                            + " months. Check the exit terms before deciding.");
        } else if (containsAny(normalized, "price", "cost", "unit", "available")) {
            answer = describe(relevant, "",
                    opportunity -> opportunity.getName() + ": "
                            + opportunity.getUnitPrice().toPlainString() + " per unit; "
                            + opportunity.getUnitsLeft()
                            + " units listed. Availability can change.");
        } else {
            answer = "I can answer questions using the listed opportunity data. Try asking "
                    + "about risk, estimated returns, lock-in, unit price, availability, exit "
                    + "terms, or how the opportunities compare.";
        }

        return new InvestorAnswerResponse(answer,
                "Educational information only; listed returns are not guaranteed. "
                        + "Verify the offering documents and seek independent advice.");
    }

    private InvestmentOpportunity findMentionedOpportunity(
            String question, List<InvestmentOpportunity> opportunities) {
        for (InvestmentOpportunity opportunity : opportunities) {
            if (question.contains(opportunity.getId().toLowerCase(Locale.ROOT))
                    || question.contains(opportunity.getName().toLowerCase(Locale.ROOT))) {
                return opportunity;
            }
        }
        return null;
    }

    private boolean asksForPersonalizedAdvice(String question) {
        return containsAny(question, "should i invest", "should i buy", "what should i buy",
                "which should i buy", "recommend an investment", "tell me what to invest");
    }

    private boolean containsAny(String question, String... terms) {
        for (String term : terms) {
            if (question.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private InvestorAnswerResponse answerComparison(List<InvestmentOpportunity> opportunities) {
        StringBuilder answer = new StringBuilder("Here are the listed differences:");
        for (InvestmentOpportunity opportunity : opportunities) {
            answer.append("\n")
                    .append(opportunity.getName())
                    .append(" - ")
                    .append(opportunity.getRisk())
                    .append(" risk, ")
                    .append(opportunity.getExpectedReturnPercent())
                    .append("% estimated return, ")
                    .append(opportunity.getLockInMonths())
                    .append("-month lock-in, ")
                    .append(opportunity.getUnitPrice().toPlainString())
                    .append(" per unit. Exit: ")
                    .append(opportunity.getExit());
        }
        return new InvestorAnswerResponse(answer.toString(),
                "These are supplied estimates and terms, not guarantees or personalized advice.");
    }

    private String describe(List<InvestmentOpportunity> opportunities, String prefix,
                            java.util.function.Function<InvestmentOpportunity, String> detail) {
        StringBuilder answer = new StringBuilder();
        for (InvestmentOpportunity opportunity : opportunities) {
            if (answer.length() > 0) {
                answer.append("\n");
            }
            answer.append(opportunity.getName()).append(": ")
                    .append(prefix).append(detail.apply(opportunity));
        }
        return answer.toString();
    }

    /** Creates one assessment containing score, affordability, reasons, and warnings. */
    private OpportunityAssessment evaluate(InvestorProfileRequest profile,
                                           InvestmentOpportunity opportunity) {
        List<String> reasons = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        int score = 50;

        // Affordability is based on whole units; partial units are never suggested.
        int unitsWithinBudget = profile.getInvestmentAmount()
                .divide(opportunity.getUnitPrice(), RoundingMode.DOWN)
                .min(BigDecimal.valueOf(opportunity.getUnitsLeft()))
                .intValue();

        if (unitsWithinBudget > 0) {
            reasons.add("Your budget covers " + unitsWithinBudget + " available unit(s).");
            score += 15;
        } else {
            warnings.add("At least one full unit is outside your entered budget.");
        }

        // The horizon is a hard constraint: shorter horizons receive a low suitability label.
        if (profile.getInvestmentHorizonMonths() >= opportunity.getLockInMonths()) {
            reasons.add("Your horizon meets the " + opportunity.getLockInMonths()
                    + "-month lock-in.");
            score += 15;
        } else {
            warnings.add("The " + opportunity.getLockInMonths()
                    + "-month lock-in exceeds your horizon.");
            score -= 25;
        }

        // Risk is also hard-gated to avoid recommending excessive risk.
        if (isRiskAllowed(profile.getRiskTolerance(), opportunity.getRisk())) {
            reasons.add("The risk level fits your selected risk tolerance.");
            score += 10;
        } else {
            warnings.add("This opportunity exceeds your selected risk tolerance.");
            score -= 30;
        }

        // Low availability makes concentration and purchase availability more risky.
        if (opportunity.getUnitsLeft() <= 3) {
            warnings.add("Only " + opportunity.getUnitsLeft()
                    + " units remain, so availability may change.");
            score -= 5;
        }

        // Capital-loss warnings are mandatory for volatile or untested opportunities.
        if (opportunity.getRisk() == RiskLevel.HIGH) {
            warnings.add("Capital can be lost; the advertised return range is not guaranteed.");
        } else if (opportunity.getRisk() == RiskLevel.MEDIUM) {
            warnings.add("Returns vary and capital may be less liquid.");
        }

        score = Math.max(0, Math.min(100, score));

        String label;
        if (unitsWithinBudget == 0 || profile.getInvestmentHorizonMonths()
                < opportunity.getLockInMonths()
                || !isRiskAllowed(profile.getRiskTolerance(), opportunity.getRisk())) {
            label = "NOT MATCHED";
            score = Math.min(score, 39);
        } else if (score >= 75) {
            label = "POTENTIAL FIT";
        } else {
            label = "CAUTION";
        }

        return new OpportunityAssessment(opportunity, label, score,
                unitsWithinBudget, reasons, warnings);
    }

    /** Prevents low or medium tolerance profiles from being routed into higher risk. */
    private boolean isRiskAllowed(RiskLevel tolerance, RiskLevel opportunityRisk) {
        if (tolerance == RiskLevel.LOW) {
            return opportunityRisk == RiskLevel.LOW;
        }
        if (tolerance == RiskLevel.MEDIUM) {
            return opportunityRisk != RiskLevel.HIGH;
        }
        return true;
    }

    /** Builds an honest summary that never promises a result or execution. */
    private String buildSummary(List<OpportunityAssessment> assessments) {
        for (OpportunityAssessment assessment : assessments) {
            if ("POTENTIAL FIT".equals(assessment.getLabel())) {
                return assessment.getOpportunity().getName()
                        + " passes the demo's checks for your stated budget, risk level, and "
                        + "time horizon. This is not a recommendation to invest. Review its "
                        + "lock-in, exit terms, and potential for loss.";
            }
        }
        return "No opportunity is a strong fit for the profile as entered. "
                + "You can compare the matched details below or adjust one profile field.";
    }
}
