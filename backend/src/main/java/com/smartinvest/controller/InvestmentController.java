package com.smartinvest.controller;

import com.smartinvest.dto.AdviceResponse;
import com.smartinvest.dto.InvestorProfileRequest;
import com.smartinvest.dto.InvestorAnswerResponse;
import com.smartinvest.dto.InvestorQuestionRequest;
import com.smartinvest.model.InvestmentOpportunity;
import com.smartinvest.repository.InvestmentOpportunityRepository;
import com.smartinvest.service.InvestmentAgentService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/** HTTP entry point for opportunity browsing and investment assessment. */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class InvestmentController {

    private final InvestmentOpportunityRepository repository;
    private final InvestmentAgentService agentService;

    public InvestmentController(InvestmentOpportunityRepository repository,
                                InvestmentAgentService agentService) {
        this.repository = repository;
        this.agentService = agentService;
    }

    /** Returns all available fictional opportunities for comparison. */
    @GetMapping("/opportunities")
    public List<InvestmentOpportunity> opportunities() {
        return repository.findAll();
    }

    /** Validates a profile and produces a ranked, explainable assessment. */
    @PostMapping("/advice")
    public AdviceResponse advice(@Valid @RequestBody InvestorProfileRequest request) {
        return agentService.assess(request);
    }

    /** Answers a bounded question using only the supplied opportunity records. */
    @PostMapping("/assistant")
    public InvestorAnswerResponse assistant(@Valid @RequestBody InvestorQuestionRequest request) {
        return agentService.answer(request.getQuestion());
    }
}
