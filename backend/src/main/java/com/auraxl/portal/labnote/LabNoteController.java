package com.auraxl.portal.labnote;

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
@RequestMapping("/api/v1/requests/{requestId}/lab-notes")
public class LabNoteController {

    private final LabNoteService service;

    public LabNoteController(LabNoteService service) {
        this.service = service;
    }

    @GetMapping
    public List<LabNoteResponse> list(@PathVariable Long requestId, @AuthenticationPrincipal Jwt jwt) {
        return service.list(requestId, CurrentUser.from(jwt));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ENGINEER', 'ADMIN')")
    public ResponseEntity<LabNoteResponse> add(
            @PathVariable Long requestId, @Valid @RequestBody AddLabNoteRequest body,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.add(requestId, body, CurrentUser.from(jwt)));
    }
}