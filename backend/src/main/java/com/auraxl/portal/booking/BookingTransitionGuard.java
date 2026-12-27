package com.auraxl.portal.booking;

import com.auraxl.portal.request.RequestStatus;
import com.auraxl.portal.request.TestRequest;
import com.auraxl.portal.request.TransitionGuard;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class BookingTransitionGuard implements TransitionGuard {

    private final BookingRepository bookings;

    public BookingTransitionGuard(BookingRepository bookings) {
        this.bookings = bookings;
    }

    @Override
    public void beforeTransition(TestRequest request, RequestStatus from, RequestStatus to) {
        if (to == RequestStatus.SCHEDULED && !bookings.existsByRequestIdAndCancelledFalse(request.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Add a lab booking before marking the request as scheduled");
        }
    }
}
