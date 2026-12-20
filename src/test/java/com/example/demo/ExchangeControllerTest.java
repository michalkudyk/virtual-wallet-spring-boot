package com.example.demo;

import com.example.demo.domain.NBPExchangeDto;
import com.example.demo.domain.NBPRates;
import com.example.demo.domain.NBPTable;
import com.example.demo.repository.WalletRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ExchangeControllerTest {

    private static final String HISTORY = "http://localhost:1/rates/{code}/last/{days}?format=json";
    private static final String TABLE = "http://localhost:1/tables/c/last/1?format=json";

    @Autowired
    private MockMvc mvc;
    @MockBean
    private RestTemplate http;

    @Test
    void historySortsByDateAndCachesEachWindow() throws Exception {
        var older = new NBPRates("1", "2026-01-02", 4, 5);
        var newer = new NBPRates("2", "2026-01-05", 4.4, 4.5);
        when(http.getForObject(HISTORY, NBPExchangeDto.class, "USD", 2))
                .thenReturn(new NBPExchangeDto("USD", List.of(newer, older)));
        when(http.getForObject(HISTORY, NBPExchangeDto.class, "USD", 1))
                .thenReturn(new NBPExchangeDto("USD", List.of(newer)));

        mvc.perform(get("/exchange/history/usd?days=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("USD"))
                .andExpect(jsonPath("$.days").value(2))
                .andExpect(jsonPath("$.bid.min").value(4.0))
                .andExpect(jsonPath("$.bid.max").value(4.4))
                .andExpect(jsonPath("$.bid.average").value(4.2))
                .andExpect(jsonPath("$.bid.changePercent").value(10.0))
                .andExpect(jsonPath("$.ask.min").value(4.5))
                .andExpect(jsonPath("$.ask.max").value(5.0))
                .andExpect(jsonPath("$.ask.average").value(4.75))
                .andExpect(jsonPath("$.ask.changePercent").value(-10.0))
                .andExpect(jsonPath("$.quotes[0].date").value("2026-01-02"))
                .andExpect(jsonPath("$.quotes[1].bid").value(4.4));
        mvc.perform(get("/exchange/history/USD?days=2")).andExpect(status().isOk());
        mvc.perform(get("/exchange/history/USD?days=1"))
                .andExpect(jsonPath("$.bid.changePercent").value(0.0));
        verify(http).getForObject(HISTORY, NBPExchangeDto.class, "USD", 2);
    }

    @Test
    void defaultsToThirtyPublications() throws Exception {
        when(http.getForObject(HISTORY, NBPExchangeDto.class, "EUR", 30))
                .thenReturn(new NBPExchangeDto("EUR", List.of(new NBPRates("1", "2026-01-02", 4, 5))));
        mvc.perform(get("/exchange/history/EUR")).andExpect(status().isOk());
        verify(http).getForObject(HISTORY, NBPExchangeDto.class, "EUR", 30);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/exchange/history/USD?days=0", "/exchange/history/USD?days=256",
            "/exchange/convert?from=USD&to=PLN&amount=0", "/exchange/convert?from=PLN&to=EUR&amount=-1"})
    void rejectsInvalidInputBeforeCallingNbp(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isBadRequest());
        verifyNoInteractions(http);
    }

    @Test
    void previewsAllDirectionsUsingOneTableWithoutWritingWallet(@Autowired ObjectMapper mapper,
                                                                 @Autowired WalletRepository repository) throws Exception {
        var table = mapper.readValue("""
                [{"table":"C","effectiveDate":"2026-01-02","rates":[
                  {"code":"USD","bid":3.9,"ask":4.0},
                  {"code":"EUR","bid":4.4,"ask":5.0}]}]
                """, NBPTable[].class);
        when(http.getForObject(TABLE, NBPTable[].class)).thenReturn(table);
        long before = repository.count();

        mvc.perform(get("/exchange/convert?from=PLN&to=usd&amount=1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourceAmount").value(1000))
                .andExpect(jsonPath("$.targetAmount").value(250.0))
                .andExpect(jsonPath("$.rate").value(0.25))
                .andExpect(jsonPath("$.effectiveDate").value("2026-01-02"));
        mvc.perform(get("/exchange/convert?from=USD&to=PLN&amount=10"))
                .andExpect(jsonPath("$.targetAmount").value(39.0));
        mvc.perform(get("/exchange/convert?from=USD&to=EUR&amount=10"))
                .andExpect(jsonPath("$.rate").value(0.78))
                .andExpect(jsonPath("$.targetAmount").value(7.8));
        mvc.perform(get("/exchange/convert?from=XYZ&to=EUR&amount=10"))
                .andExpect(status().isBadRequest());

        verify(http).getForObject(TABLE, NBPTable[].class);
        assertEquals(before, repository.count());
    }
}
