package com.auraxl.portal.query;

import com.auraxl.portal.common.PageResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class QueryController {

    private final QueryService service;

    public QueryController(QueryService service) {
        this.service = service;
    }

    @GetMapping("/requests/{requestId}/queries")
    public List<QueryThreadSummary> list(@PathVariable Long requestId, @AuthenticationPrincipal Jwt jwt) {
        return service.list(requestId, CurrentUser.from(jwt));
    }

    @PostMapping("/requests/{requestId}/queries")
    public ResponseEntity<QueryThreadDetail> start(
            @PathVariable Long requestId, @Valid @RequestBody StartQueryRequest body,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.start(requestId, body, CurrentUser.from(jwt)));
    }

    @GetMapping("/requests/{requestId}/queries/{threadId}")
    public QueryThreadDetail get(@PathVariable Long requestId, @PathVariable Long threadId,
                                 @AuthenticationPrincipal Jwt jwt) {
        return service.get(requestId, threadId, CurrentUser.from(jwt));
    }

    @PostMapping("/requests/{requestId}/queries/{threadId}/messages")
    public ResponseEntity<QueryThreadDetail> reply(
            @PathVariable Long requestId, @PathVariable Long threadId,
            @Valid @RequestBody PostMessageRequest body, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.reply(requestId, threadId, body, CurrentUser.from(jwt)));
    }

    @PostMapping("/requests/{requestId}/queries/{threadId}/resolve")
    public QueryThreadDetail resolve(@PathVariable Long requestId, @PathVariable Long threadId,
                                     @AuthenticationPrincipal Jwt jwt) {
        return service.resolve(requestId, threadId, CurrentUser.from(jwt));
    }

    @PostMapping("/requests/{requestId}/queries/{threadId}/escalate")
    @PreAuthorize("hasRole('CUSTOMER')")
    public QueryThreadDetail escalate(@PathVariable Long requestId, @PathVariable Long threadId,
                                      @AuthenticationPrincipal Jwt jwt) {
        return service.escalate(requestId, threadId, CurrentUser.from(jwt));
    }

    @GetMapping("/queries/inbox")
    @PreAuthorize("hasAnyRole('ENGINEER', 'ADMIN')")
    public PageResponse<QueryThreadSummary> inbox(
            @RequestParam(required = false) QueryStatus status,
            @RequestParam(required = false) Boolean escalated,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal Jwt jwt) {
        return service.inbox(CurrentUser.from(jwt), status, escalated, page, size);
    }
}