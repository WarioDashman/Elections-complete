package com.sem3_5.elections.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Elections API",
        version = "1.0",
        description = "REST API for the Elections platform — forums, accounts, parties, candidates and more."
    ),
    security = @SecurityRequirement(name = "cookieAuth")
)
@SecurityScheme(
    name = "cookieAuth",
    type = SecuritySchemeType.APIKEY,
    in = SecuritySchemeIn.COOKIE,
    paramName = "jwt_token",
    description = "HTTPOnly JWT cookie set on login. Include automatically by the browser."
)
public class OpenAPIConfig {
}
