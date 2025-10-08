package com.caseStudy.invitation_service.invitation_service.controller;


import com.caseStudy.invitation_service.invitation_service.dto.InvitationDTO;
import com.caseStudy.invitation_service.invitation_service.dto.PageResponse;
import com.caseStudy.invitation_service.invitation_service.service.InvitationService;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/invitations")
public class InvitationController {

    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @PostMapping
    public ResponseEntity<InvitationDTO> invite(@RequestBody InvitationDTO request) {
        InvitationDTO  invitationDTO = invitationService.invite(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(invitationDTO);
    }

    // --- Accept / Reject / Cancel (204 No Content) ---
    @PostMapping("/{id}/accept")
    public ResponseEntity<Void> accept(@PathVariable UUID id,@RequestParam(required = true) UUID userId,@RequestHeader("X-Acting-User") UUID actingUser) {
        invitationService.accept(id, userId,actingUser);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Void> reject(@PathVariable UUID id,
                                       @RequestHeader(value = "X-Acting-User", required = false) UUID actingUser) {
        invitationService.reject(id, actingUser);
        return ResponseEntity.noContent().build();
    }

    // --- List (by org OR by user) ---
    @GetMapping
    public ResponseEntity<PageResponse<InvitationDTO>> list(
            @RequestParam(required = false) UUID orgId,
            @RequestParam(required = false) UUID userId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        if ((orgId == null && userId == null) || (orgId != null && userId != null)) {
            throw new IllegalArgumentException("Either orgId or userId must be provided (exclusively).");
        }

        PageResponse<InvitationDTO> response =
                (orgId != null)
                        ? invitationService.listByOrg(orgId, pageable)
                        : invitationService.listByUser(userId, pageable);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<InvitationDTO> get(@PathVariable UUID id) {
        InvitationDTO invitationDTO=invitationService.getByID(id);
        return ResponseEntity.ok(invitationDTO);

    }
}
