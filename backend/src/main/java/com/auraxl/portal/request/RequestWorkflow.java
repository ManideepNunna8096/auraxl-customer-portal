package com.auraxl.portal.request;

import com.auraxl.portal.user.Role;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class RequestWorkflow {

    private static final Map<RequestStatus, Map<RequestStatus, Set<Role>>> RULES =
            new EnumMap<>(RequestStatus.class);

    private static final Set<Role> STAFF = EnumSet.of(Role.ENGINEER, Role.ADMIN);
    private static final Set<Role> CUSTOMER_ONLY = EnumSet.of(Role.CUSTOMER);
    private static final Set<Role> CUSTOMER_OR_ADMIN = EnumSet.of(Role.CUSTOMER, Role.ADMIN);
    private static final Set<Role> EVERYONE = EnumSet.allOf(Role.class);

    static {
        allow(RequestStatus.SUBMITTED, RequestStatus.UNDER_REVIEW, STAFF);
        allow(RequestStatus.SUBMITTED, RequestStatus.CANCELLED, CUSTOMER_OR_ADMIN);

        allow(RequestStatus.UNDER_REVIEW, RequestStatus.NEEDS_INFO, STAFF);
        allow(RequestStatus.UNDER_REVIEW, RequestStatus.QUOTED, STAFF);
        allow(RequestStatus.UNDER_REVIEW, RequestStatus.REJECTED, STAFF);
        allow(RequestStatus.UNDER_REVIEW, RequestStatus.CANCELLED, CUSTOMER_OR_ADMIN);

        allow(RequestStatus.NEEDS_INFO, RequestStatus.UNDER_REVIEW, EVERYONE);
        allow(RequestStatus.NEEDS_INFO, RequestStatus.CANCELLED, CUSTOMER_OR_ADMIN);

        // Customer approves quote; only Engineer/Admin can move back to UNDER_REVIEW to revise.
        allow(RequestStatus.QUOTED, RequestStatus.APPROVED, CUSTOMER_ONLY);
        allow(RequestStatus.QUOTED, RequestStatus.UNDER_REVIEW, STAFF);
        allow(RequestStatus.QUOTED, RequestStatus.CANCELLED, CUSTOMER_OR_ADMIN);

        allow(RequestStatus.APPROVED, RequestStatus.SCHEDULED, STAFF);
        allow(RequestStatus.APPROVED, RequestStatus.CANCELLED, CUSTOMER_OR_ADMIN);

        allow(RequestStatus.SCHEDULED, RequestStatus.IN_TESTING, STAFF);
        allow(RequestStatus.SCHEDULED, RequestStatus.CANCELLED, CUSTOMER_OR_ADMIN);

        allow(RequestStatus.IN_TESTING, RequestStatus.DEBUGGING, STAFF);
        allow(RequestStatus.IN_TESTING, RequestStatus.REPORTING, STAFF);
        allow(RequestStatus.DEBUGGING, RequestStatus.IN_TESTING, STAFF);

        allow(RequestStatus.REPORTING, RequestStatus.REPORT_DELIVERED, STAFF);
        allow(RequestStatus.REPORT_DELIVERED, RequestStatus.CLOSED, EVERYONE);
    }

    private RequestWorkflow() {
    }

    private static void allow(RequestStatus from, RequestStatus to, Set<Role> roles) {
        RULES.computeIfAbsent(from, k -> new EnumMap<>(RequestStatus.class)).put(to, roles);
    }

    public static boolean isAllowed(RequestStatus from, RequestStatus to, Role role) {
        return RULES.getOrDefault(from, Map.of()).getOrDefault(to, Set.of()).contains(role);
    }

    public static boolean existsForAnyRole(RequestStatus from, RequestStatus to) {
        return !RULES.getOrDefault(from, Map.of()).getOrDefault(to, Set.of()).isEmpty();
    }

    public static Set<RequestStatus> allowedTargets(RequestStatus from, Role role) {
        EnumSet<RequestStatus> targets = EnumSet.noneOf(RequestStatus.class);
        RULES.getOrDefault(from, Map.of()).forEach((to, roles) -> {
            if (roles.contains(role)) {
                targets.add(to);
            }
        });
        return targets;
    }

    public static boolean remarkRequired(RequestStatus to) {
        return to == RequestStatus.NEEDS_INFO || to == RequestStatus.REJECTED;
    }

    public static boolean isTerminal(RequestStatus status) {
        return status == RequestStatus.CLOSED
                || status == RequestStatus.REJECTED
                || status == RequestStatus.CANCELLED;
    }
}