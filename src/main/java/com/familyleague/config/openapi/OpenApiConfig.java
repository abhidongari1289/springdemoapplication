package com.familyleague.config.openapi;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

	private static final String BEARER_SCHEME = "bearerAuth";

	@Bean
	OpenAPI familyLeagueOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("Family League Backend API")
						.version("1.0.0")
						.description("""
								Backend APIs for the Family League prediction platform.

								**How to test:**
								1. `POST /api/auth/login` with `{"email":"admin@familyleague.local","password":"admin1234"}`
								2. Copy the `token` from the response.
								3. Click **Authorize** (top right), paste `<token>` — NOT "Bearer token", just the raw token.
								4. All protected endpoints will now send the `Authorization: Bearer <token>` header automatically.

								**Demo Accounts:**
								- Admin: `admin@familyleague.local` / `admin1234`
								- User: `user@familyleague.local` / `user1234`
								""")
						.contact(new Contact()
								.name("Family League Team")
								.email("support@familyleague.local"))
						.license(new License()
								.name("Assignment Use")))
				.addServersItem(new Server()
						.url("http://localhost:8080")
						.description("Local STS runtime"))
				// Global security requirement — all endpoints require bearer unless overridden
				.security(List.of(new SecurityRequirement().addList(BEARER_SCHEME)))
				.components(new Components()
						.addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
								.name(BEARER_SCHEME)
								.type(SecurityScheme.Type.HTTP)
								.scheme("bearer")
								.bearerFormat("JWT")
								.description("Paste the JWT token obtained from POST /api/auth/login")));
	}
}
