package com.caseStudy.invitation_service.invitation_service.exception;


import com.caseStudy.invitation_service.invitation_service.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InvitationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(InvitationNotFoundException e,
                                                        HttpServletRequest request) {
        log.warn("InvitationNotFound at {}: {}", request.getRequestURI(), e.getMessage());
        ErrorResponse error = new ErrorResponse(
                "INVITATION_NOT_FOUND",
                e.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(PendingInvitationExistsException.class)
    public ResponseEntity<ErrorResponse> handlePendingExists(PendingInvitationExistsException e,
                                                             HttpServletRequest request) {
        log.warn("PendingInvitationExists at {}: {}", request.getRequestURI(), e.getMessage());
        ErrorResponse error = new ErrorResponse(
                "PENDING_INVITATION_EXISTS",
                e.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(ReinviteNotAllowedException.class)
    public ResponseEntity<ErrorResponse> handleReinviteForbidden(ReinviteNotAllowedException e,
                                                                 HttpServletRequest request) {
        log.warn("ReinviteNotAllowed at {}: {}", request.getRequestURI(), e.getMessage());
        ErrorResponse error = new ErrorResponse(
                "REINVITE_FORBIDDEN",
                e.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(InvitationInvalidStateException.class)
    public ResponseEntity<ErrorResponse> handleInvalidState(InvitationInvalidStateException e,
                                                            HttpServletRequest request) {
        log.warn("InvitationInvalidState at {}: {}", request.getRequestURI(), e.getMessage());
        ErrorResponse error = new ErrorResponse(
                "INVITATION_INVALID_STATE",
                e.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException e,
                                                                HttpServletRequest request) {
        String errors = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + " : " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));
        ErrorResponse error = new ErrorResponse(
                "VALIDATION_ERROR",
                errors,
                request.getRequestURI(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    // Fallback
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception e, HttpServletRequest request) {
        log.error("Unhandled exception at {}: ", request.getRequestURI(), e);
        ErrorResponse error = new ErrorResponse(
                "INTERNAL_SERVER_ERROR",
                e.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
    @ExceptionHandler(ServiceDownException.class)
    public ResponseEntity<ErrorResponse> handleServiceDownState(InvitationInvalidStateException e,
                                                            HttpServletRequest request) {
        log.warn("ServiceDownException at {}: {}", request.getRequestURI(), e.getMessage());
        ErrorResponse error = new ErrorResponse(
                "SERVICE_DOWN_ERROR",
                e.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }

    @ExceptionHandler(MissingParameterException.class)
    public ResponseEntity<ErrorResponse> handleServiceDownState(MissingParameterException e,
                                                                HttpServletRequest request) {
        log.warn("MissingParameterException at {}: {}", request.getRequestURI(), e.getMessage());
        ErrorResponse error = new ErrorResponse(
                "MISSING_PARAMETER_EXCEPTION",
                e.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }


}
