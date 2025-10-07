package com.caseStudy.invitation_service.invitation_service.exception;

public class InvitationNotFoundException extends RuntimeException{
    public InvitationNotFoundException() { super("Invitation not found"); }
    public InvitationNotFoundException(String msg) { super(msg); }
}
