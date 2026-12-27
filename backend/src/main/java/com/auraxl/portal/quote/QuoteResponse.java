package com.auraxl.portal.quote;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record QuoteResponse(Long id, BigDecimal amount, String currency, LocalDate validUntil,
                            String notes, QuoteStatus status, String createdByName,
                            Instant createdAt) {

    public static QuoteResponse from(Quote q) {
        return new QuoteResponse(q.getId(), q.getAmount(), q.getCurrency(), q.getValidUntil(),
                q.getNotes(), q.getStatus(), q.getCreatedBy().getFullName(), q.getCreatedAt());
    }
}