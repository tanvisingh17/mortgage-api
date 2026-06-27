package com.application.mortgage.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InterestRate(int maturityPeriod, BigDecimal interestRate, LocalDateTime lastUpdated){}


