package com.caseStudy.invitation_service.invitation_service.controller;


import com.caseStudy.invitation_service.invitation_service.dto.InvitationDTO;
import com.caseStudy.invitation_service.invitation_service.dto.PageResponse;
import com.caseStudy.invitation_service.invitation_service.exception.MissingParameterException;
import com.caseStudy.invitation_service.invitation_service.service.InvitationService;
import io.swagger.v3.oas.annotations.Parameter;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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
    public ResponseEntity<InvitationDTO> invite(@RequestBody InvitationDTO request) {
        InvitationDTO  invitationDTO = invitationService.invite(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(invitationDTO);
    }

    // --- Accept / Reject  (204 No Content) ---
    @PostMapping("/{id}/accept")
    public ResponseEntity<Void> accept(@PathVariable UUID id,@RequestParam UUID userId) {
        invitationService.accept(id, userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Void> reject(@PathVariable UUID id) {
        invitationService.reject(id);
        return ResponseEntity.noContent().build();
    }

    // --- List (by org OR by user) ---
    @GetMapping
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
    public ResponseEntity<InvitationDTO> get(@PathVariable UUID id) {
        InvitationDTO invitationDTO=invitationService.getByID(id);
        return ResponseEntity.ok(invitationDTO);

    }
}
