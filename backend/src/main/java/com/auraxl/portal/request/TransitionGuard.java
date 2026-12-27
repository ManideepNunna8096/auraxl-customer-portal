package com.auraxl.portal.request;

/** Extension point: other features can veto or react to a status change. */
public interface TransitionGuard {

    /** Throw ResponseStatusException to block the move. */
    default void beforeTransition(TestRequest request, RequestStatus from, RequestStatus to) {
    }

    /** Runs in the same transaction, after the status has been changed. */
    default void afterTransition(TestRequest request, RequestStatus from, RequestStatus to) {
    }
}