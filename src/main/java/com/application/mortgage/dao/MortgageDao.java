package com.application.mortgage.dao;

import com.application.mortgage.model.InterestRate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MortgageDao {

    List<InterestRate> getAllInterestRates();

    InterestRate findByMaturityPeriod(int maturityPeriod);
}
