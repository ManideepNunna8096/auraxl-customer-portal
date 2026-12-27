package com.auraxl.portal.auth;

import com.auraxl.portal.security.JwtService;
import com.auraxl.portal.user.AppUser;
import com.auraxl.portal.user.AppUserRepository;
import com.auraxl.portal.user.Role;
import com.auraxl.portal.user.UserResponse;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        AppUser user = users.findByEmailIgnoreCase(request.email().trim())
                .filter(AppUser::isEnabled)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);

        // Account state and tab mismatches are revealed only after a correct password.
        switch (user.getApprovalStatus()) {
            case PENDING -> throw forbidden("Your account is waiting for admin approval.");
            case REJECTED -> throw forbidden("Your registration was not approved. Please contact AuraXL.");
            case APPROVED -> { }
        }
        if (request.portal() != null && request.portal() != user.getRole()) {
            String actual = label(user.getRole());
            throw forbidden("This account is registered as " + actual
                    + ". Please use the " + actual + " tab.");
        }

        return new LoginResponse(
                jwtService.createToken(user),
                "Bearer",
                jwtService.expiresInSeconds(),
                UserResponse.from(user));
    }

    private static String label(Role role) {
        String name = role.name().toLowerCase(Locale.ROOT);
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private static ResponseStatusException forbidden(String message) {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, message);
    }
}