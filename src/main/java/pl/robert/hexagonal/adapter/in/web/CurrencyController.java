package pl.robert.hexagonal.adapter.in.web;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.robert.hexagonal.application.port.in.CurrencyConversionUseCase;

import java.math.BigDecimal;

@RestController
public class CurrencyController {
    private final CurrencyConversionUseCase currencyConversionService;

    public CurrencyController(CurrencyConversionUseCase currencyConversionService) {
        this.currencyConversionService = currencyConversionService;
    }


    @GetMapping("/convert")
    public String convertCurrency(@RequestParam BigDecimal amount, @RequestParam String currency) {
        return currencyConversionService.convertToPln(amount, currency).toString();
    }
}
