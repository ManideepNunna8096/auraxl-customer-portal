package com.auraxl.portal.booking;

import com.auraxl.portal.request.RequestAccess;
import com.auraxl.portal.request.RequestStatus;
import com.auraxl.portal.request.RequestWorkflow;
import com.auraxl.portal.request.TestRequest;
import com.auraxl.portal.security.CurrentUser;
import com.auraxl.portal.user.AppUserRepository;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {

    private static final Set<RequestStatus> BOOKABLE = EnumSet.of(
            RequestStatus.APPROVED, RequestStatus.SCHEDULED,
            RequestStatus.IN_TESTING, RequestStatus.DEBUGGING);

    private final BookingRepository bookings;
    private final RequestAccess access;
    private final AppUserRepository users;

    public BookingService(BookingRepository bookings, RequestAccess access, AppUserRepository users) {
        this.bookings = bookings;
        this.access = access;
        this.users = users;
    }

    @Transactional
    public BookingResponse create(Long requestId, CreateBookingRequest in, CurrentUser current) {
        TestRequest request = access.loadActionable(requestId, current);

        if (!BOOKABLE.contains(request.getStatus())) {
            throw conflict("Bookings can be added after the quote is approved and until testing ends");
        }
        if (request.getEngineer() == null) {
            throw conflict("Assign an engineer before scheduling");
        }
        if (in.endDate().isBefore(in.startDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "End date must not be before start date");
        }
        if (bookings.existsByLabAreaAndCancelledFalseAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                in.labArea(), in.endDate(), in.startDate())) {
            throw conflict("That lab area is already booked for part of this period");
        }
        Long engineerId = request.getEngineer().getId();
        if (bookings.existsByEngineerIdAndCancelledFalseAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                engineerId, in.endDate(), in.startDate())) {
            throw conflict("The assigned engineer is already booked for part of this period");
        }

        Booking booking = new Booking(request, request.getEngineer(), in.labArea(),
                in.startDate(), in.endDate(), users.getReferenceById(current.id()));
        return BookingResponse.from(bookings.save(booking));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> listForRequest(Long requestId, CurrentUser current) {
        access.loadVisible(requestId, current);
        return bookings.findByRequestIdOrderByStartDateAscIdAsc(requestId).stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional
    public BookingResponse cancel(Long requestId, Long bookingId, CurrentUser current) {
        TestRequest request = access.loadActionable(requestId, current);
        if (RequestWorkflow.isTerminal(request.getStatus())) {
            throw conflict("The request is " + request.getStatus());
        }
        Booking booking = bookings.findByIdAndRequestId(bookingId, requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
        if (booking.isCancelled()) {
            throw conflict("Booking is already cancelled");
        }
        booking.cancel();
        return BookingResponse.from(bookings.saveAndFlush(booking));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> schedule(LocalDate from, LocalDate to) {
        LocalDate start = from == null ? LocalDate.now() : from;
        LocalDate end = to == null ? start.plusDays(30) : to;
        if (end.isBefore(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'to' must not be before 'from'");
        }
        return bookings
                .findByCancelledFalseAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateAscIdAsc(end, start)
                .stream().map(BookingResponse::from).toList();
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}