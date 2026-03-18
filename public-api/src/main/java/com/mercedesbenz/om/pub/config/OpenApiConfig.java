package com.mercedesbenz.om.pub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class OpenApiConfig {
    private  String swaggerUrl = "om-int.bbm-or.nonprod.ce.cloud.corpintra.net/dev";
    @Bean
    public OpenAPI openApi() {
        final var key = "bearerAuth";
        return new OpenAPI().servers(getServers())
                .addSecurityItem(new SecurityRequirement()
                        .addList(key))
                .components(
                        new Components()
                                .addSecuritySchemes(key,
                                        new SecurityScheme()
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")))
                .info(new Info()
                        .title("Online Retrieval")
                        .description("OR Public API Swagger Docs")
                        .version("1.0"));
    }
    private List<Server> getServers() {
        List<Server> servers = new ArrayList<>();
        Server server = new Server();
        server.setUrl(swaggerUrl);
        servers.add(server);
        return servers;
    }
}
