package com.auraxl.portal.request;

import com.auraxl.portal.catalog.TestStandard;
import com.auraxl.portal.catalog.TestStandardResponse;
import com.auraxl.portal.user.AppUser;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public record TestRequestResponse(
        Long id, String requestNo, String title, String eutName, String eutDescription,
        Set<VoltageClass> voltageClasses, Set<InterfaceType> interfaces,
        List<TestStandardResponse> standards,
        Priority priority, RequestStatus status, LocalDate targetReportDate,
        Long organizationId, String organizationName,
        Long createdById, String createdByName,
        Long engineerId, String engineerName,
        Long version, Instant createdAt, Instant updatedAt) {

    public static TestRequestResponse from(TestRequest r) {
        AppUser engineer = r.getEngineer();
        return new TestRequestResponse(
                r.getId(), r.getRequestNo(), r.getTitle(), r.getEutName(), r.getEutDescription(),
                new LinkedHashSet<>(r.getVoltageClasses()),
                new LinkedHashSet<>(r.getInterfaces()),
                r.getStandards().stream()
                        .sorted(Comparator.comparing(TestStandard::getCode)
                                .thenComparing(TestStandard::getTitle))
                        .map(TestStandardResponse::from)
                        .toList(),
                r.getPriority(), r.getStatus(), r.getTargetReportDate(),
                r.getOrganization().getId(), r.getOrganization().getName(),
                r.getCreatedBy().getId(), r.getCreatedBy().getFullName(),
                engineer == null ? null : engineer.getId(),
                engineer == null ? null : engineer.getFullName(),
                r.getVersion(), r.getCreatedAt(), r.getUpdatedAt());
    }
}