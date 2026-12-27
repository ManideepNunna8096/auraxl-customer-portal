package com.auraxl.portal.request;

import com.auraxl.portal.catalog.TestCategory;
import com.auraxl.portal.common.PageResponse;
import com.auraxl.portal.security.CurrentUser;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/requests")
public class TestRequestController {

    private final TestRequestService service;

    public TestRequestController(TestRequestService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<TestRequestResponse> create(
            @Valid @RequestBody CreateTestRequest body, @AuthenticationPrincipal Jwt jwt) {
        TestRequestResponse created = service.create(body, CurrentUser.from(jwt));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public PageResponse<TestRequestSummary> list(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) Long engineerId,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) TestCategory category,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal Jwt jwt) {
        RequestFilter filter = new RequestFilter(status, engineerId, priority, category, q);
        return service.list(CurrentUser.from(jwt), filter, page, size);
    }

    @GetMapping("/{id}")
    public TestRequestResponse get(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.get(id, CurrentUser.from(jwt));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public TestRequestResponse update(
            @PathVariable Long id, @Valid @RequestBody UpdateTestRequest body,
            @AuthenticationPrincipal Jwt jwt) {
        return service.update(id, body, CurrentUser.from(jwt));
    }
}