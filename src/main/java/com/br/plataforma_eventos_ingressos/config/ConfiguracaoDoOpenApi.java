package com.br.plataforma_eventos_ingressos.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracaoDoOpenApi {

    @Bean
    public OpenAPI openApi() {
        final String esquemaBearer = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("Plataforma de Eventos e Ingressos")
                        .description("API para criacao de eventos, reservas, pagamento simulado, ingressos com QR Code e validacao na portaria.")
                        .version("v1"))
                .addSecurityItem(new SecurityRequirement().addList(esquemaBearer))
                .components(new Components().addSecuritySchemes(esquemaBearer,
                        new SecurityScheme()
                                .name(esquemaBearer)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
