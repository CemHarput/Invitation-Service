package com.caseStudy.invitation_service.invitation_service.exception;

public class ReinviteNotAllowedException extends RuntimeException{
    public ReinviteNotAllowedException() { super("Reinvite is not allowed after a REJECTED invitation."); }
    public ReinviteNotAllowedException(String msg) { super(msg); }
}
