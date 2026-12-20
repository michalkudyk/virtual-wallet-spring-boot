package com.example.demo.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WalletSummaryDto(WalletStateDto state, BigDecimal totalPln, LocalDate valuationDate) {
}
