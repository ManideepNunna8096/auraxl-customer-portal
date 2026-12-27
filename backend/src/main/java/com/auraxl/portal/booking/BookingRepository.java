package com.auraxl.portal.booking;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Two date ranges overlap when existing.start <= new.end and existing.end >= new.start.
    boolean existsByLabAreaAndCancelledFalseAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            LabArea labArea, LocalDate newEnd, LocalDate newStart);

    boolean existsByEngineerIdAndCancelledFalseAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long engineerId, LocalDate newEnd, LocalDate newStart);

    boolean existsByRequestIdAndCancelledFalse(Long requestId);

    @EntityGraph(attributePaths = {"request", "engineer"})
    List<Booking> findByRequestIdOrderByStartDateAscIdAsc(Long requestId);

    @EntityGraph(attributePaths = {"request", "engineer"})
    Optional<Booking> findByIdAndRequestId(Long id, Long requestId);

    @EntityGraph(attributePaths = {"request", "engineer"})
    List<Booking> findByCancelledFalseAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateAscIdAsc(
            LocalDate to, LocalDate from);
}