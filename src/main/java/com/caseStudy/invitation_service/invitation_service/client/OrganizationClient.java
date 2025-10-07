package com.caseStudy.invitation_service.invitation_service.client;

import com.caseStudy.invitation_service.invitation_service.dto.OrganizationDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient(name = "organization-service", url = "${clients.organization-service.base-url}")
public interface OrganizationClient {
    @GetMapping("/api/organizations/{id}")
    OrganizationDTO getOrg(@PathVariable("id") UUID id);

    @PostMapping("/api/organizations/{orgId}/members")
    void addMember(@PathVariable UUID orgId, @RequestBody UUID userId);
}