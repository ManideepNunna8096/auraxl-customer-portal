package com.auraxl.portal.quote;

import com.auraxl.portal.request.RequestStatus;
import com.auraxl.portal.request.TestRequest;
import com.auraxl.portal.request.TransitionGuard;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class QuoteTransitionGuard implements TransitionGuard {

    private final QuoteRepository quotes;

    public QuoteTransitionGuard(QuoteRepository quotes) {
        this.quotes = quotes;
    }

    @Override
    public void beforeTransition(TestRequest request, RequestStatus from, RequestStatus to) {
        if (to == RequestStatus.QUOTED) {
            issuedQuote(request, "Issue a quote before marking the request as quoted");
        }
        if (to == RequestStatus.APPROVED) {
            Quote quote = issuedQuote(request, "There is no active quote to approve");
            if (quote.getValidUntil().isBefore(LocalDate.now())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "The quote has expired. Ask AuraXL for a revised quote.");
            }
        }
    }

    @Override
    public void afterTransition(TestRequest request, RequestStatus from, RequestStatus to) {
        if (to == RequestStatus.APPROVED) {
            quotes.findByRequestIdAndStatus(request.getId(), QuoteStatus.ISSUED)
                    .forEach(Quote::markAccepted);
        }
    }

    private Quote issuedQuote(TestRequest request, String message) {
        return quotes.findFirstByRequestIdAndStatusOrderByIdDesc(request.getId(), QuoteStatus.ISSUED)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, message));
    }
}