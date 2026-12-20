package com.example.demo;

import com.example.demo.domain.*;
import com.example.demo.repository.WalletRepository;
import com.example.demo.service.MetalService;
import com.example.demo.service.NBPService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static java.math.BigDecimal.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WalletControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private WalletRepository repository;
    @MockBean
    private NBPService nbp;
    @MockBean
    private MetalService metals;

    @Test
    void emptySummaryDoesNotCreateStateOrFetchQuotes() throws Exception {
        mvc.perform(get("/wallet/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state.pln").value(0))
                .andExpect(jsonPath("$.state.xau").value(0))
                .andExpect(jsonPath("$.totalPln").value(0))
                .andExpect(jsonPath("$.valuationDate").value(LocalDate.now().toString()));
        assertEquals(0, repository.count());
        verifyNoInteractions(nbp, metals);
    }

    @Test
    void plnOnlySummarySkipsMarketData() throws Exception {
        repository.save(snapshot().pln(TEN).build());
        mvc.perform(get("/wallet/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPln").value(10.0));
        verifyNoInteractions(nbp, metals);
    }

    @Test
    void valuesOnlyLatestSnapshotAtBidAndRoundsOnce() throws Exception {
        repository.save(snapshot().pln(valueOf(999)).build());
        var latest = repository.save(snapshot().pln(TEN).usd(ONE).eur(ONE).gbp(ONE)
                .chf(ONE).jpy(TEN).xau(valueOf(0.5)).xag(valueOf(2)).build());
        when(nbp.currentTable()).thenReturn(new NBPTable(LocalDate.of(2026, 1, 2), List.of(
                new NBPTable.Rate("USD", valueOf(4), valueOf(4.1)),
                new NBPTable.Rate("EUR", valueOf(4.104), valueOf(4.2)),
                new NBPTable.Rate("GBP", valueOf(5.004), valueOf(5.1)),
                new NBPTable.Rate("CHF", valueOf(4.5), valueOf(4.6)),
                new NBPTable.Rate("JPY", valueOf(0.025), valueOf(0.026)))));
        when(nbp.currentGoldExchange()).thenReturn(new NBPGoldDto[]{new NBPGoldDto("2026-01-02", 400)});
        when(metals.currentExchange()).thenReturn(new MetalExchangeDto("USD", new MetalRates(1, 0.04, 0, 0, 0, 0)));

        mvc.perform(get("/wallet/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state.id").value(latest.getId()))
                .andExpect(jsonPath("$.state.pln").value(10))
                .andExpect(jsonPath("$.totalPln").value(427.86));
        verify(nbp).currentTable();
        verify(nbp, never()).getBid(anyString());
    }

    private WalletState.WalletStateBuilder snapshot() {
        return WalletState.builder().pln(ZERO).usd(ZERO).eur(ZERO).gbp(ZERO)
                .chf(ZERO).jpy(ZERO).xau(ZERO).xag(ZERO).transactionLogger(new TransactionLogger());
    }

    @Test
    void missingRecordsReturn404() throws Exception {
        mvc.perform(get("/wallet/state/-1")).andExpect(status().isNotFound());
        mvc.perform(get("/wallet/transaction/-1")).andExpect(status().isNotFound());
    }

    @Test
    void invalidAmountsAndInsufficientFundsReturn400() throws Exception {
        mvc.perform(post("/wallet/change_pln").contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/wallet/sell_eur").contentType(APPLICATION_JSON).content("{\"value\":null}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/wallet/buy_usd").contentType(APPLICATION_JSON).content("{\"value\":-1}"))
                .andExpect(status().isBadRequest());
        repository.save(snapshot().build());
        when(nbp.getAsk("usd")).thenReturn(4.0);
        mvc.perform(post("/wallet/buy_usd").contentType(APPLICATION_JSON).content("{\"value\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Insufficient funds"));
    }
}
