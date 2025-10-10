package com.caseStudy.invitation_service.invitation_service.controller;


import com.caseStudy.invitation_service.invitation_service.dto.InvitationDTO;
import com.caseStudy.invitation_service.invitation_service.dto.PageResponse;
import com.caseStudy.invitation_service.invitation_service.exception.MissingParameterException;
import com.caseStudy.invitation_service.invitation_service.service.InvitationService;
import io.swagger.v3.oas.annotations.Operation;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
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
    @Operation(
            summary = "Create an invitation",
            description = "Creates an invitation to add a user to an organization. Business rules (e.g., no duplicate pending invitations) are enforced by the service."
    )
    public ResponseEntity<InvitationDTO> invite(@RequestBody InvitationDTO request) {
        InvitationDTO  invitationDTO = invitationService.invite(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(invitationDTO);
    }

    // --- Accept / Reject  (204 No Content) ---
    @PostMapping("/{id}/accept")
    @Operation(
            summary = "Accept an invitation",
            description = "Accepts the invitation identified by ID. Caller must provide the userId of the invitee."
    )
    public ResponseEntity<Void> accept(@PathVariable UUID id,@RequestHeader("X-Acting-User") UUID actingUserId) {
        invitationService.accept(id, actingUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reject")
    @Operation(
            summary = "Reject an invitation",
            description = "Rejects the invitation identified by ID."
    )
    public ResponseEntity<Void> reject(@PathVariable UUID id) {
        invitationService.reject(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping
    @Operation(
            summary = "List invitations",
            description = "Returns a paged list of invitations filtered by organization, user, or both. At least one of orgId or userId must be provided. Results are sorted by createdAt DESC by default."
    )
    public ResponseEntity<PageResponse<InvitationDTO>> list(
            @RequestParam(required = false) UUID orgId,
            @RequestParam(required = false) UUID userId,
            @ParameterObject @SortDefault.SortDefaults(@SortDefault(sort = "createdAt", direction = Sort.Direction.DESC)) Pageable pageable
    ) {
        if (orgId == null && userId == null) {
            throw new MissingParameterException("At least one of orgId or userId must be provided.");
        }

        PageResponse<InvitationDTO> response;
        if (orgId != null && userId != null) {
            response = invitationService.listByOrgAndUser(orgId, userId, pageable);
        } else if (orgId != null) {
            response = invitationService.listByOrg(orgId, pageable);
        } else {
            response = invitationService.listByUser(userId, pageable);
        }

        return ResponseEntity.ok(response);
    }
    @GetMapping("/{id}")
    @Operation(
            summary = "Get invitation by ID",
            description = "Returns a single invitation by UUID."
    )
    public ResponseEntity<InvitationDTO> get(@PathVariable UUID id) {
        InvitationDTO invitationDTO=invitationService.getByID(id);
        return ResponseEntity.ok(invitationDTO);

    }
}
