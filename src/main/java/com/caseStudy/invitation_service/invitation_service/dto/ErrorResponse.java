package com.caseStudy.invitation_service.invitation_service.dto;

import java.time.Instant;

public record ErrorResponse(String code, String message, String path, Instant timestamp) {

}
