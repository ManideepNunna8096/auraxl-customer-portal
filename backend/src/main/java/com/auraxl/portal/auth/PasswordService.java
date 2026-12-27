package com.auraxl.portal.auth;

import com.auraxl.portal.mail.EmailService;
import com.auraxl.portal.user.AppUser;
import com.auraxl.portal.user.AppUserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PasswordService {

    private static final Duration TOKEN_TTL = Duration.ofMinutes(30);
    private final SecureRandom random = new SecureRandom();

    private final AppUserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public PasswordService(AppUserRepository users,
                           PasswordResetTokenRepository tokens,
                           PasswordEncoder passwordEncoder,
                           EmailService emailService) {
        this.users = users;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public void requestReset(String email) {
        users.findByEmailIgnoreCase(email.trim())
                .filter(AppUser::isEnabled)
                .ifPresent(user -> {
                    String rawToken = generateToken();
                    String hash = sha256(rawToken);
                    tokens.save(new PasswordResetToken(user, hash, Instant.now().plus(TOKEN_TTL)));

                    String resetUrl = emailService.getFrontendUrl() + "/reset-password?token=" + rawToken;
                    String body = """
                            Hello %s,

                            We received a request to reset your AuraXL Customer Portal password.
                            Click the link below (valid for 30 minutes):

                            %s

                            If you did not request this, you can safely ignore this email.

                            — AuraXL (Auraexcel Pvt Ltd)
                            """.formatted(user.getFullName(), resetUrl);

                    emailService.send(user.getEmail(), "[AuraXL] Password Reset Link", body);
                });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest in) {
        String hash = sha256(in.token().trim());
        PasswordResetToken token = tokens.findByTokenHash(hash)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid or expired reset link"));

        if (token.isUsed() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid or expired reset link");
        }

        AppUser user = token.getUser();
        user.setPasswordHash(passwordEncoder.encode(in.newPassword()));
        token.markUsed();
        users.save(user);
        tokens.save(token);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest in) {
        AppUser user = users.findWithOrganizationById(userId)
                .filter(AppUser::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Account not available"));

        if (!passwordEncoder.matches(in.currentPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(in.newPassword()));
        users.save(user);
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}