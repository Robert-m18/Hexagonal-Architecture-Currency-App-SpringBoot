package pl.robert.hexagonal.adapter.out.persistence;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "conversion_history")
public class ConversionHistoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String currency;
    private BigDecimal amount;
    @Column(precision = 19, scale = 6)
    private BigDecimal rate;
    @Column(name = "result_pln") private BigDecimal resultPln;
    @Column(name = "created_at") private Instant createdAt;

    protected ConversionHistoryEntity() {}   // wymagany przez JPA

    public ConversionHistoryEntity(String currency, BigDecimal amount, BigDecimal rate, Instant createdAt, BigDecimal resultPln) {
        this.currency = currency;
        this.amount = amount;
        this.rate = rate;
        this.createdAt = createdAt;
        this.resultPln = resultPln;
    }

    public Long getId() {
        return id;
    }


    public String getCurrency() {
        return currency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public BigDecimal getResultPln() {
        return resultPln;
    }
}
