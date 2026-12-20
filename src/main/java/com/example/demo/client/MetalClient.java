package com.example.demo.client;

import com.example.demo.domain.MetalExchangeDto;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;


@Component
@RequiredArgsConstructor
public class MetalClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(MetalClient.class);
    private final RestTemplate restTemplate;

    @Value("${metals.api.url}")
    private String apiUrl;

    @Value("${metals.api.key}")
    private String apiKey;

    @Cacheable(value = "metals", unless = "#result == null || #result.rates == null")
    public MetalExchangeDto getExchange() {
        try {
            return restTemplate.getForObject(
                    apiUrl + "?access_key={key}&base=USD&symbols=XAU,XAG,XPD,XPT,XRH",
                    MetalExchangeDto.class, apiKey);
        } catch (RestClientException e) {
            LOGGER.error("Metals-API request failed ({})", e.getClass().getSimpleName());
            throw new RuntimeException();
        }
    }

}
