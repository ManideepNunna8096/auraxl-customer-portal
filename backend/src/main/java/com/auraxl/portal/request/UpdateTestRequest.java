package com.auraxl.portal.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.Set;

public record UpdateTestRequest(
        @NotNull Long version,
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 150) String eutName,
        @NotBlank @Size(min = 10, max = 4000) String eutDescription,
        @NotEmpty Set<VoltageClass> voltageClasses,
        Set<InterfaceType> interfaces,
        @NotEmpty Set<Long> standardIds,
        Priority priority,
        @FutureOrPresent LocalDate targetReportDate) {
}