package com.auraxl.portal.query;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StartQueryRequest(
        @NotBlank @Size(max = 150) String subject,
        @NotBlank @Size(max = 2000) String body,
        Long attachmentId) {
}