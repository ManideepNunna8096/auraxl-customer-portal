package com.auraxl.portal.user;

public record UserResponse(Long id, String fullName, String email, Role role,
                           Long organizationId, String organizationName) {

    public static UserResponse from(AppUser u) {
        return new UserResponse(
                u.getId(),
                u.getFullName(),
                u.getEmail(),
                u.getRole(),
                u.getOrganization().getId(),
                u.getOrganization().getName());
    }
}
