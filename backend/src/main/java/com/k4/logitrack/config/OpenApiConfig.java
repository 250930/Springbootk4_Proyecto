package com.k4.logitrack.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//Swagger: http://localhost:8080/swagger-ui.html
//Haz login, copia el token y pegalo en el boton Authorize (sin la palabra Bearer)
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("LogiTrack S.A. - API de Gestion y Auditoria de Bodegas")
                        .version("1.0")
                        .description("Sistema backend para controlar bodegas, productos, movimientos de inventario "
                                + "(entradas, salidas y transferencias) y la auditoria automatica de cambios. "
                                + "Protegido con JWT y roles ADMIN / EMPLEADO.")
                        .contact(new Contact().name("LogiTrack S.A.")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
