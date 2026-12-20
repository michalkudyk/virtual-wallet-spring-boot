package com.example.demo.client;

import com.example.demo.domain.NBPExchangeDto;
import com.example.demo.domain.NBPTable;
import com.example.demo.domain.NBPGoldDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class NBPClient {

    private final RestTemplate restTemplate;

    @Value("${nbp.api.rates-url}")
    private String ratesUrl;

    @Value("${nbp.api.table-url}")
    private String tableUrl;

    @Value("${nbp.api.gold-url}")
    private String goldUrl;

    @Cacheable(value = "nbpRates", key = "#p0.toUpperCase(T(java.util.Locale).ROOT)",
            unless = "#result == null || #result.rates == null || #result.rates.isEmpty()")
    public NBPExchangeDto getExchange(String code) {
        String url = ratesUrl + "/{code}/last/1?format=json";
        return restTemplate.getForObject(url, NBPExchangeDto.class, code);
    }

    @Cacheable(value = "nbpHistory", unless = "#result == null || #result.rates == null || #result.rates.isEmpty()")
    public NBPExchangeDto getHistory(String code, int days) {
        return restTemplate.getForObject(ratesUrl + "/{code}/last/{days}?format=json",
                NBPExchangeDto.class, code, days);
    }

    @Cacheable("nbpTableC")
    public NBPTable getTableC() {
        var tables = restTemplate.getForObject(tableUrl + "/last/1?format=json", NBPTable[].class);
        if (tables == null || tables.length == 0 || tables[0].rates().isEmpty()) {
            throw new IllegalStateException("NBP table C unavailable");
        }
        return tables[0];
    }

    @Cacheable(value = "nbpGold", unless = "#result == null || #result.length == 0")
    public NBPGoldDto[] getGoldExchange() {
        return restTemplate.getForObject(goldUrl + "/last/1?format=json", NBPGoldDto[].class);
    }
}
