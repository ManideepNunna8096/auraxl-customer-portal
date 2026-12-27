package com.auraxl.portal.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TransitionRequest(
        @NotNull RequestStatus targetStatus,
        @Size(max = 500) String remark) {
}
