package com.example.demo.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ExchangeHistoryDto(String code, int days, Statistics bid, Statistics ask, List<Quote> quotes) {
    public record Quote(LocalDate date, BigDecimal bid, BigDecimal ask) {}

    public record Statistics(BigDecimal min, BigDecimal max, BigDecimal average, BigDecimal changePercent) {}
}
