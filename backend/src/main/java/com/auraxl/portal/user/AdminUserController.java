package com.auraxl.portal.user;

import com.auraxl.portal.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final AdminUserService service;

    public AdminUserController(AdminUserService service) {
        this.service = service;
    }

    @GetMapping
    public List<AdminUserResponse> list() {
        return service.listAll();
    }

    @PostMapping("/staff")
    public ResponseEntity<AdminUserResponse> createStaff(@Valid @RequestBody CreateStaffUserRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createStaff(body));
    }

    @PostMapping("/{id}/approve")
    public AdminUserResponse approve(@PathVariable Long id) {
        return service.approve(id);
    }

    @PostMapping("/{id}/reject")
    public AdminUserResponse reject(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.reject(id, CurrentUser.from(jwt));
    }

    @PostMapping("/{id}/enable")
    public AdminUserResponse enable(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.setEnabled(id, true, CurrentUser.from(jwt));
    }

    @PostMapping("/{id}/disable")
    public AdminUserResponse disable(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.setEnabled(id, false, CurrentUser.from(jwt));
    }
}