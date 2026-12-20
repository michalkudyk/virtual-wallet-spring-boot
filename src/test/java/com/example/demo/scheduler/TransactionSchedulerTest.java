package com.example.demo.scheduler;

import com.example.demo.domain.WalletState;
import com.example.demo.service.DbService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;

class TransactionSchedulerTest {

    @Test
    void buysHalfTheAffordableWholeDollarsRoundedDown() throws Exception {
        DbService service = mock(DbService.class);
        var state = WalletState.builder().pln(new BigDecimal("1007.99"))
                .usd(BigDecimal.TEN).plnToUsd(4.2).build();
        when(service.updatePlnToUsd()).thenReturn(state);
        when(service.getWalletStatusHistory()).thenReturn(List.of(state));

        new TransactionScheduler(service).activate();

        verify(service).sellUSD(BigDecimal.valueOf(5));
        verify(service).buyUSD(BigDecimal.valueOf(119));
    }
}
