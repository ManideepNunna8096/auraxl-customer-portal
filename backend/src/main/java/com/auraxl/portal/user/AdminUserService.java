package com.auraxl.portal.user;

import com.auraxl.portal.security.CurrentUser;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminUserService {

    private final AppUserRepository users;
    private final OrganizationRepository organizations;
    private final PasswordEncoder passwordEncoder;

    public AdminUserService(AppUserRepository users,
                            OrganizationRepository organizations,
                            PasswordEncoder passwordEncoder) {
        this.users = users;
        this.organizations = organizations;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> listAll() {
        return users.findAllByOrderByFullNameAsc().stream()
                .map(AdminUserResponse::from)
                .toList();
    }

    @Transactional
    public AdminUserResponse approve(Long id) {
        AppUser user = findUser(id);
        user.setApprovalStatus(ApprovalStatus.APPROVED);
        user.setEnabled(true);
        return AdminUserResponse.from(users.saveAndFlush(user));
    }

    @Transactional
    public AdminUserResponse reject(Long id, CurrentUser current) {
        if (id.equals(current.id())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You cannot reject your own admin account");
        }
        AppUser user = findUser(id);
        user.setApprovalStatus(ApprovalStatus.REJECTED);
        return AdminUserResponse.from(users.saveAndFlush(user));
    }

    @Transactional
    public AdminUserResponse setEnabled(Long id, boolean enabled, CurrentUser current) {
        if (!enabled && id.equals(current.id())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You cannot disable your own admin account");
        }
        AppUser user = findUser(id);
        user.setEnabled(enabled);
        return AdminUserResponse.from(users.saveAndFlush(user));
    }

    @Transactional
    public AdminUserResponse createStaff(CreateStaffUserRequest in) {
        if (in.role() == Role.CUSTOMER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only ENGINEER or ADMIN accounts can be created here");
        }
        String email = in.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "An account with this email already exists");
        }
        Organization internal = organizations.findFirstByTypeOrderByIdAsc(OrganizationType.INTERNAL)
                .orElseThrow(() -> new IllegalStateException("No internal organization configured"));

        AppUser created = new AppUser(
                internal,
                in.fullName().trim(),
                email,
                passwordEncoder.encode(in.password()),
                in.role(),
                ApprovalStatus.APPROVED);
        return AdminUserResponse.from(users.saveAndFlush(created));
    }

    private AppUser findUser(Long id) {
        return users.findWithOrganizationById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}