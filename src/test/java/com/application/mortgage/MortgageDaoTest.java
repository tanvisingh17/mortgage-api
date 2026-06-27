package com.application.mortgage;

import com.application.mortgage.dao.MortgageDaoImplementation;
import com.application.mortgage.model.InterestRate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MortgageDaoTest {
    private MortgageDaoImplementation mortgageDao;

    @BeforeEach
    void setUp() {
        mortgageDao = new MortgageDaoImplementation();
        mortgageDao.init(); // manually call @PostConstruct
    }

    @Test
    void shouldReturnThreeInterestRates() {
        List<InterestRate> rates = mortgageDao.getAllInterestRates();
        assertEquals(3, rates.size());
    }

    @Test
    void shouldReturnCorrectRateForMaturityPeriod() {
        InterestRate rate = mortgageDao.findByMaturityPeriod(10);
        assertEquals(10, rate.maturityPeriod());
        assertEquals(new BigDecimal("3.5"), rate.interestRate());
    }

    @Test
    void shouldReturnMaturityPeriodNotFound() {
        assertThrows(
                IllegalArgumentException.class,
                () -> mortgageDao.findByMaturityPeriod(99) // ← method call goes here
        );
    }

}
