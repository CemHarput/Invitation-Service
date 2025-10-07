package com.caseStudy.invitation_service.invitation_service.client;


import com.caseStudy.invitation_service.invitation_service.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "user-service", url = "${clients.user-service.base-url}")
public interface UserClient {

    @GetMapping("/api/users/{id}")
    UserDTO getUser(@PathVariable("id") UUID id);
}
