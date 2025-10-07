package com.caseStudy.invitation_service.invitation_service.exception;

public class ServiceDownException extends RuntimeException {
    public ServiceDownException() { super("The service that you send request is unavailable."); }
    public ServiceDownException(String msg) { super(msg); }
}
