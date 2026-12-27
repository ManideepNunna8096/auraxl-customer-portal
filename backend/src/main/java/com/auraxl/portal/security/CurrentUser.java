package com.auraxl.portal.security;

import com.auraxl.portal.user.Role;
import org.springframework.security.oauth2.jwt.Jwt;

public record CurrentUser(Long id, Role role, Long orgId) {

    public static CurrentUser from(Jwt jwt) {
        return new CurrentUser(
                Long.valueOf(jwt.getSubject()),
                Role.valueOf(jwt.getClaimAsString("role")),
                ((Number) jwt.getClaim("orgId")).longValue());
    }
}
