package com.auraxl.portal.booking;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateBookingRequest(
        @NotNull LabArea labArea,
        @NotNull @FutureOrPresent LocalDate startDate,
        @NotNull LocalDate endDate) {
}