package com.caseStudy.invitation_service.invitation_service.exception;

public class PendingInvitationExistsException extends RuntimeException{
    public PendingInvitationExistsException() { super("There is already a pending invitation for this user in this organization."); }
    public PendingInvitationExistsException(String msg) { super(msg); }
}
