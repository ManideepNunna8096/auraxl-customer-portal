package com.auraxl.portal.attachment;

import java.time.Instant;

public record AttachmentResponse(Long id, AttachmentCategory category, String fileName,
                                 String contentType, long sizeBytes, String sha256,
                                 Long uploadedById, String uploadedByName, Instant createdAt) {

    public static AttachmentResponse from(Attachment a) {
        return new AttachmentResponse(a.getId(), a.getCategory(), a.getOriginalName(),
                a.getContentType(), a.getSizeBytes(), a.getSha256(),
                a.getUploadedBy().getId(), a.getUploadedBy().getFullName(), a.getCreatedAt());
    }
}