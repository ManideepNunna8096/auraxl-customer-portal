package com.auraxl.portal.query;

import com.auraxl.portal.user.Role;
import java.time.Instant;

public record QueryMessageResponse(Long id, Long authorId, String authorName, Role authorRole,
                                   String body, Long attachmentId, String attachmentName,
                                   Instant createdAt) {

    public static QueryMessageResponse from(QueryMessage m) {
        return new QueryMessageResponse(
                m.getId(), m.getAuthor().getId(), m.getAuthor().getFullName(), m.getAuthor().getRole(),
                m.getBody(),
                m.getAttachment() == null ? null : m.getAttachment().getId(),
                m.getAttachment() == null ? null : m.getAttachment().getOriginalName(),
                m.getCreatedAt());
    }
}