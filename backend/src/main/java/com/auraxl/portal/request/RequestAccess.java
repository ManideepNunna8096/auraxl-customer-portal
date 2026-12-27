package com.auraxl.portal.request;

import com.auraxl.portal.security.CurrentUser;
import com.auraxl.portal.user.Role;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class RequestAccess {

    private final TestRequestRepository requests;

    public RequestAccess(TestRequestRepository requests) {
        this.requests = requests;
    }

    /** Customers can only see their own organization's requests; others get 404, not 403. */
    public TestRequest loadVisible(Long id, CurrentUser current) {
        TestRequest request = requests.findDetailedById(id)
                .orElseThrow(RequestAccess::notFound);
        if (current.role() == Role.CUSTOMER
                && !request.getOrganization().getId().equals(current.orgId())) {
            throw notFound();
        }
        return request;
    }

    /** Admins act on anything; engineers only on their own assignments. */
    public boolean canAct(TestRequest request, CurrentUser current) {
        return switch (current.role()) {
            case ADMIN, CUSTOMER -> true;
            case ENGINEER -> request.getEngineer() != null
                    && request.getEngineer().getId().equals(current.id());
        };
    }

    public TestRequest loadActionable(Long id, CurrentUser current) {
        TestRequest request = loadVisible(id, current);
        if (!canAct(request, current)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the assigned engineer or an admin can do this");
        }
        return request;
    }

    public static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found");
    }
}
