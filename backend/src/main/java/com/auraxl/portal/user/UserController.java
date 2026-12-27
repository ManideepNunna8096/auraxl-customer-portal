package com.auraxl.portal.user;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> users() {
        return service.listAll();
    }

    @GetMapping("/engineers")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENGINEER')")
    public List<UserResponse> engineers() {
        return service.listEngineers();
    }
}