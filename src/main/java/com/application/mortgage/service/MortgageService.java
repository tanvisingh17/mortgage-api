package com.application.mortgage.service;

import com.application.mortgage.dao.MortgageDao;
import com.application.mortgage.dto.MortgageCheckRequest;
import com.application.mortgage.dto.MortgageCheckResponse;
import com.application.mortgage.model.InterestRate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class MortgageService {

    private final MortgageDao mortgageDao;

    public MortgageService(MortgageDao mortgageDao) {
        this.mortgageDao = mortgageDao;
    }

    public List<InterestRate> getAllInterestRates() {
        return mortgageDao.getAllInterestRates();
    }

    public MortgageCheckResponse checkMortgage(MortgageCheckRequest request) {

        // Step 1 — fetch interest rate by maturity period from DAO
        InterestRate interestRate = mortgageDao.findByMaturityPeriod(request.maturityPeriod());

                // Step 2 — extract values from request
                BigDecimal loanValue = request.loanValue();
                BigDecimal homeValue = request.homeValue();
                BigDecimal income    = request.income();

                // Step 3 — calculate max loan (business rule 1)
                BigDecimal maxLoan = income.multiply(BigDecimal.valueOf(4));

        // Step 4 — calculate monthly interest rate
        // annual rate → divide by 100 → divide by 12
        int months = request.maturityPeriod() * 12;
        BigDecimal monthlyRate = interestRate.interestRate()
                .divide(BigDecimal.valueOf(100),10,RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(12),10, RoundingMode.HALF_UP);

        // Step 5 — check feasibility FIRST
        boolean feasible = loanValue.compareTo(maxLoan)<=0 && loanValue.compareTo(homeValue)<=0;

                // Step 6 — calculate monthly cost ONLY if feasible
                BigDecimal monthlyCost = feasible
                ? calculateMonthlyCost(loanValue, monthlyRate, months)
                : BigDecimal.ZERO;

        // Step 7 — return using record constructor
        return new MortgageCheckResponse(feasible, monthlyCost);// your code here
    }

    private BigDecimal calculateMonthlyCost(BigDecimal loanValue,
                                            BigDecimal monthlyRate,
                                            int months) {
        // M = P * [r(1+r)^n] / [(1+r)^n - 1]
                BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
                BigDecimal onePlusRPowN = onePlusR.pow(months);
                BigDecimal numerator   = monthlyRate.multiply(onePlusRPowN);
                BigDecimal denominator = onePlusRPowN.subtract(BigDecimal.ONE);

        return loanValue.multiply(
                numerator.divide(denominator, 10, RoundingMode.HALF_UP)
        );
    }
}
