package com.auraxl.portal.request;

import java.time.Instant;

public record TestRequestSummary(
        Long id, String requestNo, String title, String eutName,
        Priority priority, RequestStatus status,
        String organizationName, String engineerName,
        Instant createdAt, Instant updatedAt) {

    public static TestRequestSummary from(TestRequest r) {
        return new TestRequestSummary(
                r.getId(), r.getRequestNo(), r.getTitle(), r.getEutName(),
                r.getPriority(), r.getStatus(),
                r.getOrganization().getName(),
                r.getEngineer() == null ? null : r.getEngineer().getFullName(),
                r.getCreatedAt(), r.getUpdatedAt());
    }
}