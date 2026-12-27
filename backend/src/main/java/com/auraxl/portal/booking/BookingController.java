package com.auraxl.portal.booking;

import com.auraxl.portal.security.CurrentUser;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @GetMapping("/requests/{requestId}/bookings")
    public List<BookingResponse> list(@PathVariable Long requestId, @AuthenticationPrincipal Jwt jwt) {
        return service.listForRequest(requestId, CurrentUser.from(jwt));
    }

    @PostMapping("/requests/{requestId}/bookings")
    @PreAuthorize("hasAnyRole('ENGINEER', 'ADMIN')")
    public ResponseEntity<BookingResponse> create(
            @PathVariable Long requestId, @Valid @RequestBody CreateBookingRequest body,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(requestId, body, CurrentUser.from(jwt)));
    }

    @PostMapping("/requests/{requestId}/bookings/{bookingId}/cancel")
    @PreAuthorize("hasAnyRole('ENGINEER', 'ADMIN')")
    public BookingResponse cancel(@PathVariable Long requestId, @PathVariable Long bookingId,
                                  @AuthenticationPrincipal Jwt jwt) {
        return service.cancel(requestId, bookingId, CurrentUser.from(jwt));
    }

    @GetMapping("/bookings")
    @PreAuthorize("hasAnyRole('ENGINEER', 'ADMIN')")
    public List<BookingResponse> schedule(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.schedule(from, to);
    }
}