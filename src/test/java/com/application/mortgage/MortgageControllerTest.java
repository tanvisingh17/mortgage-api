package com.application.mortgage;

import com.application.mortgage.controller.MortgageController;
import com.application.mortgage.dto.MortgageCheckResponse;
import com.application.mortgage.model.InterestRate;
import com.application.mortgage.service.MortgageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@WebMvcTest(MortgageController.class)
public class MortgageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MortgageService mortgageService;

    @Test
    void shouldReturn400WhenIncomeIsNegative() throws Exception {
        String requestBody = """
            {
                "income": -1000,
                "maturityPeriod": 10,
                "loanValue": 30000,
                "homeValue": 200000
            }
            """;

        mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenloanValueIsNegative() throws Exception {
        String requestBody = """
            {
                "income": 10000,
                "maturityPeriod": 10,
                "loanValue": -30000,
                "homeValue": 200000
            }
            """;

        mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenhomeValueIsNegative() throws Exception {
        String requestBody = """
            {
                "income": 10000,
                "maturityPeriod": 10,
                "loanValue": 30000,
                "homeValue": -200000
            }
            """;

        mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenMaturityPeriodIsNegative() throws Exception {
        String requestBody = """
            {
                "income": 10000,
                "maturityPeriod": -10,
                "loanValue": 30000,
                "homeValue": 200000
            }
            """;

        mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn200WhenGettingInterestRates() throws Exception {
        when(mortgageService.getAllInterestRates())
                .thenReturn(List.of(
                        new InterestRate(10, new BigDecimal("3.5"), LocalDateTime.now())
                ));

        mockMvc.perform(get("/api/interest-rates")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn200WhenRequestIsValid() throws Exception {
        MortgageCheckResponse mockResponse =
                new MortgageCheckResponse(true, new BigDecimal("1541.43"));

        when(mortgageService.checkMortgage(any()))
                .thenReturn(mockResponse);

        String requestBody = """
        {
            "income": 80000,
            "maturityPeriod": 20,
            "loanValue": 250000,
            "homeValue": 300000
        }
        """;

        mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feasible").value(true))
                .andExpect(jsonPath("$.monthlyCost").value(1541.43));
    }

    @Test
    void shouldReturn400WhenIncomeIsNull() throws Exception {
        String requestBody = """
        {
            "income": null,
            "maturityPeriod": 10,
            "loanValue": 30000,
            "homeValue": 200000
        }
        """;

        mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }
}
