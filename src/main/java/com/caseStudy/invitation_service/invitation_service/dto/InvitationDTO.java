package com.caseStudy.invitation_service.invitation_service.dto;

import com.caseStudy.invitation_service.invitation_service.model.Invitation;

import java.util.UUID;

public record InvitationDTO (String status, String invitationMessage, UUID userId, UUID orgId){

    public static InvitationDTO convertFromInvitation(Invitation invitation){
        return new InvitationDTO(
                invitation.getStatus().toString(),
                invitation.getInvitationMessage(),
                invitation.getUserId(),
                invitation.getOrganizationId()
        );
    }
}
