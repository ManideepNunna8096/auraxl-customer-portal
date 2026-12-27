package com.auraxl.portal.request;

import jakarta.validation.constraints.NotNull;

public record AssignEngineerRequest(@NotNull Long engineerId) {
}
