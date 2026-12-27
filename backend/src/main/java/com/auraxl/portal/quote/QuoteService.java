package com.auraxl.portal.quote;

import com.auraxl.portal.request.RequestAccess;
import com.auraxl.portal.request.RequestStatus;
import com.auraxl.portal.request.TestRequest;
import com.auraxl.portal.security.CurrentUser;
import com.auraxl.portal.user.AppUserRepository;
import com.auraxl.portal.user.Role;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class QuoteService {

    /** Customers see quotes only once the request has reached QUOTED. */
    private static final Set<RequestStatus> CUSTOMER_VISIBLE = EnumSet.of(
            RequestStatus.QUOTED, RequestStatus.APPROVED, RequestStatus.SCHEDULED,
            RequestStatus.IN_TESTING, RequestStatus.DEBUGGING, RequestStatus.REPORTING,
            RequestStatus.REPORT_DELIVERED, RequestStatus.CLOSED);

    private final QuoteRepository quotes;
    private final RequestAccess access;
    private final AppUserRepository users;

    public QuoteService(QuoteRepository quotes, RequestAccess access, AppUserRepository users) {
        this.quotes = quotes;
        this.access = access;
        this.users = users;
    }

    @Transactional
    public QuoteResponse issue(Long requestId, IssueQuoteRequest in, CurrentUser current) {
        TestRequest request = access.loadActionable(requestId, current);
        if (request.getStatus() != RequestStatus.UNDER_REVIEW) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Quotes can only be issued while the request is under review");
        }

        // Retire the previous quote first; flush so the unique "one ISSUED quote" index
        // sees the change before the new row is inserted.
        quotes.findByRequestIdAndStatus(requestId, QuoteStatus.ISSUED)
                .forEach(Quote::markSuperseded);
        quotes.flush();

        Quote quote = new Quote(request, in.amount(),
                in.currency() == null ? "INR" : in.currency(),
                in.validUntil(),
                in.notes() == null || in.notes().isBlank() ? null : in.notes().trim(),
                users.getReferenceById(current.id()));
        return QuoteResponse.from(quotes.save(quote));
    }

    @Transactional(readOnly = true)
    public List<QuoteResponse> list(Long requestId, CurrentUser current) {
        TestRequest request = access.loadVisible(requestId, current);
        boolean customer = current.role() == Role.CUSTOMER;
        if (customer && !CUSTOMER_VISIBLE.contains(request.getStatus())) {
            return List.of();
        }
        return quotes.findByRequestIdOrderByIdDesc(requestId).stream()
                .filter(q -> !customer || q.getStatus() != QuoteStatus.SUPERSEDED)
                .map(QuoteResponse::from)
                .toList();
    }
}
