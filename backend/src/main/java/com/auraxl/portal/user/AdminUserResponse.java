package com.auraxl.portal.user;

public record AdminUserResponse(
        Long id,
        String fullName,
        String email,
        Role role,
        Long organizationId,
        String organizationName,
        boolean enabled,
        ApprovalStatus approvalStatus) {

    public static AdminUserResponse from(AppUser u) {
        return new AdminUserResponse(
                u.getId(),
                u.getFullName(),
                u.getEmail(),
                u.getRole(),
                u.getOrganization().getId(),
                u.getOrganization().getName(),
                u.isEnabled(),
                u.getApprovalStatus());
    }
}