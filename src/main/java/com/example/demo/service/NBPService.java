package com.example.demo.service;

import com.example.demo.client.NBPClient;
import com.example.demo.controller.IncorrectInputException;
import com.example.demo.domain.ConversionDto;
import com.example.demo.domain.ExchangeHistoryDto;
import com.example.demo.domain.ExchangeHistoryDto.Quote;
import com.example.demo.domain.ExchangeHistoryDto.Statistics;
import com.example.demo.domain.NBPExchangeDto;
import com.example.demo.domain.NBPGoldDto;
import com.example.demo.domain.NBPTable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static java.math.BigDecimal.*;
import static java.math.MathContext.DECIMAL128;
import static java.math.RoundingMode.HALF_UP;
import static java.util.Collections.max;
import static java.util.Collections.min;

@Service
public class NBPService {

    private final NBPClient nbpClient;

    public NBPService(NBPClient nbpClient) {
        this.nbpClient = nbpClient;
    }

    public NBPExchangeDto currentExchange(String code) {
        return nbpClient.getExchange(code);
    }

    public NBPGoldDto[] currentGoldExchange() {
        return nbpClient.getGoldExchange();
    }

    public double getAsk(String code) {
        return nbpClient.getExchange(code).getRates().get(0).getAsk();
    }

    public double getBid(String code) {
        return nbpClient.getExchange(code).getRates().get(0).getBid();
    }

    public NBPTable currentTable() {
        return nbpClient.getTableC();
    }

    public ConversionDto convert(String from, String to, BigDecimal amount) {
        String source = from.toUpperCase(Locale.ROOT);
        String target = to.toUpperCase(Locale.ROOT);
        NBPTable table = currentTable();
        BigDecimal bid = source.equals("PLN") ? ONE
                : table.find(source).orElseThrow(IncorrectInputException::new).bid();
        BigDecimal ask = target.equals("PLN") ? ONE
                : table.find(target).orElseThrow(IncorrectInputException::new).ask();
        boolean sameCurrency = source.equals(target);
        BigDecimal rate = sameCurrency ? ONE : bid.divide(ask, DECIMAL128);
        BigDecimal result = sameCurrency ? amount.setScale(2, HALF_UP)
                : amount.multiply(bid).divide(ask, 2, HALF_UP);
        return new ConversionDto(source, target, amount, result, rate, table.effectiveDate());
    }

    public ExchangeHistoryDto history(String code, int days) {
        String currency = code.toUpperCase(Locale.ROOT);
        NBPExchangeDto history;
        try {
            history = nbpClient.getHistory(currency, days);
        } catch (HttpClientErrorException.NotFound e) {
            throw new IncorrectInputException();
        }
        List<Quote> quotes = history.getRates().stream()
                .map(rate -> new Quote(LocalDate.parse(rate.getEffectiveDate()),
                        valueOf(rate.getBid()), valueOf(rate.getAsk())))
                .sorted(Comparator.comparing(Quote::date))
                .toList();
        if (quotes.isEmpty()) {
            throw new IncorrectInputException();
        }
        return new ExchangeHistoryDto(currency, quotes.size(),
                statistics(quotes.stream().map(Quote::bid).toList()),
                statistics(quotes.stream().map(Quote::ask).toList()), quotes);
    }

    private Statistics statistics(List<BigDecimal> values) {
        BigDecimal sum = values.stream().reduce(ZERO, BigDecimal::add);
        BigDecimal average = sum.divide(valueOf(values.size()), 8, HALF_UP);
        BigDecimal first = values.getFirst();
        BigDecimal change = values.getLast().subtract(first).movePointRight(2).divide(first, 4, HALF_UP);
        return new Statistics(min(values), max(values), average, change);
    }
}
