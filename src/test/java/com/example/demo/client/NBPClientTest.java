package com.example.demo.client;

import com.example.demo.domain.MetalExchangeDto;
import com.example.demo.domain.NBPExchangeDto;
import com.example.demo.domain.NBPGoldDto;
import com.example.demo.domain.NBPRates;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class NBPClientTest {

    @MockBean
    private RestTemplate http;

    @Autowired
    private NBPClient client;

    @Test
    void cachesLatestRateAcrossCodeCase() {
        String url = "http://localhost:1/rates/{code}/last/1?format=json";
        var quote = new NBPExchangeDto("USD", List.of(new NBPRates("1", "2026-01-02", 4, 4.1)));
        when(http.getForObject(url, NBPExchangeDto.class, "usd")).thenReturn(quote);

        assertEquals(quote, client.getExchange("usd"));
        assertEquals(quote, client.getExchange("USD"));
        verify(http).getForObject(url, NBPExchangeDto.class, "usd");
        verifyNoMoreInteractions(http);
    }

    @Test
    void retriesAfterFailureAndCachesLatestGoldPrice() {
        String url = "http://localhost:1/gold/last/1?format=json";
        var gold = new NBPGoldDto[]{new NBPGoldDto("2026-01-02", 400)};
        when(http.getForObject(url, NBPGoldDto[].class))
                .thenThrow(new RestClientException("Unavailable")).thenReturn(gold);

        assertThrows(RestClientException.class, client::getGoldExchange);
        assertArrayEquals(gold, client.getGoldExchange());
        assertArrayEquals(gold, client.getGoldExchange());
        verify(http, times(2)).getForObject(url, NBPGoldDto[].class);
    }

    @Test
    void cachesMetalQuotes(@Autowired MetalClient metals, @Autowired ObjectMapper mapper) throws Exception {
        String url = "http://localhost:1/latest?access_key={key}&base=USD&symbols=XAU,XAG,XPD,XPT,XRH";
        var quote = mapper.readValue("""
                {"base":"USD","rates":{"XAG":0.04}}
                """, MetalExchangeDto.class);
        when(http.getForObject(url, MetalExchangeDto.class, "")).thenReturn(quote);

        assertEquals(0.04, metals.getExchange().getRates().getXag());
        assertEquals(quote, metals.getExchange());
        verify(http).getForObject(url, MetalExchangeDto.class, "");
    }
}
