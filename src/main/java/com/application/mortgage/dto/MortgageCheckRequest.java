package com.application.mortgage.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MortgageCheckRequest(@NotNull @Positive BigDecimal income, @Positive int maturityPeriod, @NotNull @Positive BigDecimal loanValue, @NotNull @Positive BigDecimal homeValue) {}
