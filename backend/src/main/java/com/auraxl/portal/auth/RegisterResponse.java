package com.auraxl.portal.auth;

import com.auraxl.portal.user.ApprovalStatus;

public record RegisterResponse(ApprovalStatus approvalStatus, String message) {
}