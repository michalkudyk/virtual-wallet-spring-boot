package com.example.demo.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public record NBPTable(LocalDate effectiveDate, List<Rate> rates) {
    public record Rate(String code, BigDecimal bid, BigDecimal ask) {}

    public Optional<Rate> find(String code) {
        return rates.stream().filter(rate -> rate.code().equalsIgnoreCase(code)).findFirst();
    }
}
