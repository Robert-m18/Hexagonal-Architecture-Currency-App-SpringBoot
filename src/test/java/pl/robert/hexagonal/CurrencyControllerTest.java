package pl.robert.hexagonal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.robert.hexagonal.application.port.in.CurrencyConversionUseCase;
import pl.robert.hexagonal.domain.exceptions.RateUnavailableException;
import pl.robert.hexagonal.domain.exceptions.UnknownCurrencyException;
import pl.robert.hexagonal.adapter.in.web.CurrencyController;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@WebMvcTest(CurrencyController.class)
public class CurrencyControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    private CurrencyConversionUseCase service;

    @Test
    void returnsConvertedAmount() throws Exception {
        when(service.convertToPln(new BigDecimal("100"), "EUR"))
                .thenReturn(new BigDecimal("443.20"));

        mockMvc.perform(get("/convert").param("amount", "100").param("currency", "EUR"))
                .andExpect(status().isOk())
                .andExpect(content().string("443.20"));
    }

    @Test
    void unknownCurrencyGives400() throws Exception {
        when(service.convertToPln(any(), eq("XYZ")))
                .thenThrow(new UnknownCurrencyException("XYZ", null));

        mockMvc.perform(get("/convert").param("amount", "100").param("currency", "XYZ"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rateUnavailableGives503WithRetryAfter() throws Exception {
        when(service.convertToPln(any(), any()))
                .thenThrow(new RateUnavailableException("down"));

        mockMvc.perform(get("/convert").param("amount", "100").param("currency", "EUR"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string("Retry-After", "30"));
    }
}

