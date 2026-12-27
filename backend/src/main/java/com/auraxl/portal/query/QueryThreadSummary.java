package com.auraxl.portal.query;

import java.time.Instant;

public record QueryThreadSummary(Long id, Long requestId, String requestNo, String subject,
                                 QueryStatus status, boolean escalated, Instant escalatedAt,
                                 boolean overdue, int messageCount, String createdByName,
                                 Instant createdAt, Instant lastActivityAt) {

    public static QueryThreadSummary from(QueryThread t, boolean overdue) {
        return new QueryThreadSummary(
                t.getId(), t.getRequest().getId(), t.getRequest().getRequestNo(), t.getSubject(),
                t.getStatus(), t.isEscalated(), t.getEscalatedAt(), overdue, t.getMessageCount(),
                t.getCreatedBy().getFullName(), t.getCreatedAt(), t.getLastActivityAt());
    }
}