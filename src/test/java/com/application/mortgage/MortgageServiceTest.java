package com.application.mortgage;

import com.application.mortgage.dao.MortgageDao;
import com.application.mortgage.dto.MortgageCheckRequest;
import com.application.mortgage.dto.MortgageCheckResponse;
import com.application.mortgage.model.InterestRate;
import com.application.mortgage.service.MortgageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)  // tells JUnit to use Mockito
class MortgageServiceTest {

    @Mock
    MortgageDao mortgageDao;  // fake DAO — you control what it returns

    @InjectMocks
    MortgageService mortgageService;  // real service — with fake DAO injected

    @Test
    void shouldReturnFeasibleWhenMortgageIsWithinLimits() {
        // GIVEN
        MortgageCheckRequest request = new MortgageCheckRequest(
            new BigDecimal("10000"),  // income
            10,                        // maturityPeriod
            new BigDecimal("30000"),  // loanValue — within 4x income (40000)
            new BigDecimal("200000")  // homeValue — loan below home value
        );

        // tell the fake DAO what to return when findByMaturityPeriod(10) is called
        when(mortgageDao.findByMaturityPeriod(10))
            .thenReturn(new InterestRate(10, new BigDecimal("3.5"), LocalDateTime.now()));

        // WHEN
        MortgageCheckResponse response = mortgageService.checkMortgage(request);

        // THEN
        assertTrue(response.feasible());
        assertTrue(response.monthlyCost().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void shouldReturnErrorWhenLoanExceedsFourTimesIncome(){
        MortgageCheckRequest request = new MortgageCheckRequest(
                new BigDecimal("10000"),
                10,
                new BigDecimal("45000"),
                new BigDecimal("200000")
        );

        when(mortgageDao.findByMaturityPeriod(10))
                .thenReturn(new InterestRate(10, new BigDecimal("3.5"), LocalDateTime.now()));

        MortgageCheckResponse response = mortgageService.checkMortgage(request);

        assertFalse(response.feasible());
        assertEquals(0, response.monthlyCost().compareTo(BigDecimal.ZERO));

    }

    @Test
    void shouldReturnErrorWhenLoanExceedsHomeValue(){
        MortgageCheckRequest request = new MortgageCheckRequest(
                new BigDecimal("10000"),
                10,
                new BigDecimal("300000"),
                new BigDecimal("200000")
        );

        when(mortgageDao.findByMaturityPeriod(10))
                .thenReturn(new InterestRate(10, new BigDecimal("3.5"), LocalDateTime.now()));

        MortgageCheckResponse response = mortgageService.checkMortgage(request);

        assertFalse(response.feasible());
        assertEquals(0, response.monthlyCost().compareTo(BigDecimal.ZERO));

    }

    @Test
    void shouldReturnErrorWhenMaturityPeriodNotFound(){
        MortgageCheckRequest request = new MortgageCheckRequest(
                new BigDecimal("10000"),
                15,
                new BigDecimal("30000"),
                new BigDecimal("200000")
        );

        when(mortgageDao.findByMaturityPeriod(15))
                .thenThrow(new IllegalArgumentException("No interest rate found for the given maturity period 15"));

        assertThrows(
                IllegalArgumentException.class,  // expected exception type
                () -> mortgageService.checkMortgage(request)  // code that should throw
        );

    }

}