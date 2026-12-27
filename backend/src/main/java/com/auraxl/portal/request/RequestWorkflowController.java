package com.auraxl.portal.request;

import com.auraxl.portal.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/requests/{id}")
public class RequestWorkflowController {

    private final RequestWorkflowService service;

    public RequestWorkflowController(RequestWorkflowService service) {
        this.service = service;
    }

    @GetMapping("/transitions")
    public Set<RequestStatus> transitions(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.allowedTransitions(id, CurrentUser.from(jwt));
    }

    @PostMapping("/transitions")
    public TestRequestResponse transition(
            @PathVariable Long id, @Valid @RequestBody TransitionRequest body,
            @AuthenticationPrincipal Jwt jwt) {
        return service.transition(id, body, CurrentUser.from(jwt));
    }

    @GetMapping("/history")
    public List<StatusHistoryResponse> history(@PathVariable Long id,
                                               @AuthenticationPrincipal Jwt jwt) {
        return service.history(id, CurrentUser.from(jwt));
    }

    @PutMapping("/assignee")
    @PreAuthorize("hasRole('ADMIN')")
    public TestRequestResponse assign(
            @PathVariable Long id, @Valid @RequestBody AssignEngineerRequest body,
            @AuthenticationPrincipal Jwt jwt) {
        return service.assign(id, body, CurrentUser.from(jwt));
    }
}
