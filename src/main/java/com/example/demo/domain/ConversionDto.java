package com.example.demo.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ConversionDto(String from, String to, BigDecimal sourceAmount, BigDecimal targetAmount,
                            BigDecimal rate, LocalDate effectiveDate) {}
