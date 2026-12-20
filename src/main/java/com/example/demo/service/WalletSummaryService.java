package com.example.demo.service;

import com.example.demo.domain.NBPTable;
import com.example.demo.domain.WalletStateDto;
import com.example.demo.domain.WalletSummaryDto;
import com.example.demo.mapper.WalletStateMapper;
import com.example.demo.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Map;

import static java.math.BigDecimal.ZERO;
import static java.math.BigDecimal.valueOf;

@Service
@RequiredArgsConstructor
public class WalletSummaryService {

    private final WalletRepository repository;
    private final WalletStateMapper mapper;
    private final NBPService nbp;
    private final MetalService metals;

    public WalletSummaryDto getSummary() {
        WalletStateDto state = repository.findFirstByOrderByIdDesc()
                .map(mapper::mapToWalletStateDto)
                .orElseGet(this::emptyWallet);

        Map<String, BigDecimal> balances = Map.of(
                "USD", state.getUsd().add(silverInUsd(state.getXag())),
                "EUR", state.getEur(), "GBP", state.getGbp(),
                "CHF", state.getChf(), "JPY", state.getJpy());
        BigDecimal total = state.getPln().add(gold(state.getXau())).add(currenciesInPln(balances));

        return new WalletSummaryDto(state, total.setScale(2, RoundingMode.HALF_UP), LocalDate.now());
    }

    private WalletStateDto emptyWallet() {
        return WalletStateDto.builder()
                .pln(ZERO).usd(ZERO).eur(ZERO).gbp(ZERO).chf(ZERO).jpy(ZERO)
                .xau(ZERO).xag(ZERO).plnToUsd(0.0).build();
    }

    private BigDecimal currenciesInPln(Map<String, BigDecimal> balances) {
        if (balances.values().stream().allMatch(amount -> amount.signum() == 0)) {
            return ZERO;
        }
        NBPTable table = nbp.currentTable();
        BigDecimal total = ZERO;
        for (var entry : balances.entrySet()) {
            if (entry.getValue().signum() != 0) {
                var rate = table.find(entry.getKey()).orElseThrow();
                total = total.add(entry.getValue().multiply(rate.bid()));
            }
        }
        return total;
    }

    private BigDecimal gold(BigDecimal amount) {
        return amount.signum() == 0 ? ZERO : amount.multiply(valueOf(nbp.currentGoldExchange()[0].getCena()));
    }

    private BigDecimal silverInUsd(BigDecimal amount) {
        if (amount.signum() == 0) {
            return ZERO;
        }
        var quote = metals.currentExchange();
        // With USD as the base, Metals-API returns ounces per dollar.
        if (quote == null || quote.getRates() == null || quote.getRates().getXag() <= 0) {
            throw new IllegalStateException("Silver quote unavailable");
        }
        return amount.divide(valueOf(quote.getRates().getXag()), java.math.MathContext.DECIMAL128);
    }
}
