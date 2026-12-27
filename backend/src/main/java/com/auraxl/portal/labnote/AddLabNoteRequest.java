package com.auraxl.portal.labnote;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AddLabNoteRequest(
        @NotNull LabNoteType type,
        @NotBlank @Size(max = 2000) String body,
        boolean customerVisible) {
}