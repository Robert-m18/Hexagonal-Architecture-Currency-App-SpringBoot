package pl.robert.hexagonal.domain.model;

import java.math.BigDecimal;
import java.time.Instant;


public record ConversionRecord(Long id, String currency, BigDecimal amount,
                               BigDecimal rate, BigDecimal resultPln, Instant createdAt) {}
