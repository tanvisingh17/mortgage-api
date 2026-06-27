package com.application.mortgage.controller;

import com.application.mortgage.dto.MortgageCheckRequest;
import com.application.mortgage.dto.MortgageCheckResponse;
import com.application.mortgage.model.InterestRate;
import com.application.mortgage.service.MortgageService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MortgageController {

    private final MortgageService mortgageService;

    public MortgageController(MortgageService mortgageService){
        this.mortgageService = mortgageService;
    }

    @GetMapping("/api/interest-rates")
    public List<InterestRate> getInterestRates(){
       return mortgageService.getAllInterestRates();
    }

    @PostMapping("/api/mortgage-check")
    public MortgageCheckResponse checkMortgage(@Valid @RequestBody MortgageCheckRequest mortgageCheckRequest){
        return mortgageService.checkMortgage(mortgageCheckRequest);
    }


}
