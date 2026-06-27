package com.application.mortgage.dao;

import com.application.mortgage.model.InterestRate;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class MortgageDaoImplementation implements MortgageDao{

    private List<InterestRate> interestRates;

    @PostConstruct
    public void init(){
        interestRates = List.of(
        new InterestRate(10, new BigDecimal("3.5"), LocalDateTime.now()),
        new InterestRate(20, new BigDecimal("4.2"), LocalDateTime.now()),
        new InterestRate(30, new BigDecimal("5.0"), LocalDateTime.now())
        );
    }

    @Override
    public List<InterestRate> getAllInterestRates() {
        return interestRates;
    }

    @Override
    public InterestRate findByMaturityPeriod(int maturityPeriod) {
        return interestRates.stream()
                .filter(interestRate-> interestRate.maturityPeriod() == maturityPeriod)
                .findFirst()
                .orElseThrow(()-> new IllegalArgumentException("No interest rate found for the given maturity period " + maturityPeriod));
    }
}
