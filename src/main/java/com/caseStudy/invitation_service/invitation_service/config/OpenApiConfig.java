package com.caseStudy.invitation_service.invitation_service.config;

import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;

import java.util.Optional;


@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI userServiceOpenAPI() {
        return new OpenAPI().info(new Info().title("Invitation Service API").description("Case study for Invitation Service's Endpoints").version("v1")).externalDocs(new ExternalDocumentation().description("API Docs").url("http://localhost:8080/v3/api-docs"));
    }


    private static Parameter buildActingUserHeader() {
        return new Parameter().in(ParameterIn.HEADER.toString()).name("X-Acting-User").description("Acting user id (UUID) – for auditing").required(true).schema(new StringSchema().format("uuid").example("2ac9dca0-b2f4-45c6-bb6c-649912d756f8"));
    }

    @Bean
    public OpenApiCustomizer xUserIdOnlyForWriteOps() {
        return openApi -> openApi.getPaths().values().forEach(pathItem -> pathItem.readOperationsMap().forEach((method, op) -> {

            if (method == PathItem.HttpMethod.GET || method == PathItem.HttpMethod.OPTIONS || method == PathItem.HttpMethod.HEAD) {
                return;
            }
            boolean exists = Optional.ofNullable(op.getParameters()).orElseGet(java.util.List::of).stream().anyMatch(p -> "header".equalsIgnoreCase(p.getIn()) && "X-Acting-User".equalsIgnoreCase(p.getName()));

            if (!exists) {
                op.addParametersItem(buildActingUserHeader());
            }
        }));
    }
}
