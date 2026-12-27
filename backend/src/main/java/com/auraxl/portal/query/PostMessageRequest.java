package com.auraxl.portal.query;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostMessageRequest(
        @NotBlank @Size(max = 2000) String body,
        Long attachmentId) {
}