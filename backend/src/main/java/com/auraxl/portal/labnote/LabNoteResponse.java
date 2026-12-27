package com.auraxl.portal.labnote;

import java.time.Instant;

public record LabNoteResponse(Long id, LabNoteType type, String body, boolean customerVisible,
                              String authorName, Instant createdAt) {

    public static LabNoteResponse from(LabNote n) {
        return new LabNoteResponse(n.getId(), n.getType(), n.getBody(), n.isCustomerVisible(),
                n.getAuthor().getFullName(), n.getCreatedAt());
    }
}
