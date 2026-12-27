package com.auraxl.portal.request;

import java.time.Instant;

public record StatusHistoryResponse(Long id, RequestStatus fromStatus, RequestStatus toStatus,
                                    Long changedById, String changedByName,
                                    String remark, Instant changedAt) {

    public static StatusHistoryResponse from(StatusHistory h) {
        return new StatusHistoryResponse(
                h.getId(), h.getFromStatus(), h.getToStatus(),
                h.getChangedBy().getId(), h.getChangedBy().getFullName(),
                h.getRemark(), h.getChangedAt());
    }
}