package com.auraxl.portal.auth;

import com.auraxl.portal.user.AppUser;
import com.auraxl.portal.user.AppUserRepository;
import com.auraxl.portal.user.ApprovalStatus;
import com.auraxl.portal.user.Organization;
import com.auraxl.portal.user.OrganizationRepository;
import com.auraxl.portal.user.OrganizationType;
import com.auraxl.portal.user.Role;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RegistrationService {

    private final AppUserRepository users;
    private final OrganizationRepository organizations;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(AppUserRepository users, OrganizationRepository organizations,
                               PasswordEncoder passwordEncoder) {
        this.users = users;
        this.organizations = organizations;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest in) {
        if (in.role() == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Admin accounts cannot be self-registered");
        }
        String email = in.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "An account with this email already exists");
        }

        try {
            Organization organization;
            ApprovalStatus status;

            if (in.role() == Role.ENGINEER) {
                organization = organizations.findFirstByTypeOrderByIdAsc(OrganizationType.INTERNAL)
                        .orElseThrow(() -> new IllegalStateException("No internal organization configured"));
                status = ApprovalStatus.PENDING;
            } else {
                String company = in.companyName() == null ? "" : in.companyName().trim();
                if (company.isEmpty()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Company name is required for customers");
                }
                var existing = organizations.findByNameIgnoreCase(company);
                if (existing.isPresent()) {
                    if (existing.get().getType() != OrganizationType.CUSTOMER) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "That company name is not available");
                    }
                    organization = existing.get();
                    status = ApprovalStatus.PENDING;
                } else {
                    organization = organizations.saveAndFlush(
                            new Organization(company, OrganizationType.CUSTOMER, null));
                    status = ApprovalStatus.APPROVED;
                }
            }

            users.saveAndFlush(new AppUser(organization, in.fullName().trim(), email,
                    passwordEncoder.encode(in.password()), in.role(), status));

            return new RegisterResponse(status, status == ApprovalStatus.APPROVED
                    ? "Your account is ready. You can sign in now."
                    : "Your account was created and is waiting for admin approval.");
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Could not create the account. The email or company may already be registered.");
        }
    }
}