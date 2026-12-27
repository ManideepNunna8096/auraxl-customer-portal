package com.auraxl.portal.booking;

import java.time.LocalDate;

public record BookingResponse(Long id, Long requestId, String requestNo, LabArea labArea,
                              String engineerName, LocalDate startDate, LocalDate endDate,
                              boolean cancelled) {

    public static BookingResponse from(Booking b) {
        return new BookingResponse(b.getId(), b.getRequest().getId(), b.getRequest().getRequestNo(),
                b.getLabArea(), b.getEngineer().getFullName(),
                b.getStartDate(), b.getEndDate(), b.isCancelled());
    }
}