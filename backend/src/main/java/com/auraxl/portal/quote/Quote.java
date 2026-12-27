package com.auraxl.portal.quote;

import com.auraxl.portal.request.TestRequest;
import com.auraxl.portal.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "quote")
public class Quote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, updatable = false)
    private TestRequest request;

    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal amount;

    @Column(nullable = false, length = 3, updatable = false)
    private String currency;

    @Column(name = "valid_until", nullable = false, updatable = false)
    private LocalDate validUntil;

    @Column(length = 1000, updatable = false)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private QuoteStatus status = QuoteStatus.ISSUED;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    private AppUser createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Quote() {
        // required by JPA
    }

    public Quote(TestRequest request, BigDecimal amount, String currency,
                 LocalDate validUntil, String notes, AppUser createdBy) {
        this.request = request;
        this.amount = amount;
        this.currency = currency;
        this.validUntil = validUntil;
        this.notes = notes;
        this.createdBy = createdBy;
    }

    public void markAccepted() { this.status = QuoteStatus.ACCEPTED; }
    public void markSuperseded() { this.status = QuoteStatus.SUPERSEDED; }

    public Long getId() { return id; }
    public TestRequest getRequest() { return request; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public LocalDate getValidUntil() { return validUntil; }
    public String getNotes() { return notes; }
    public QuoteStatus getStatus() { return status; }
    public AppUser getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}