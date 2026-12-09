package com.api.agenda.config;

import com.scalar.maven.webmvc.ScalarWebMvcAutoConfiguration;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(ScalarWebMvcAutoConfiguration.class)
@OpenAPIDefinition(
        info = @Info(
                title = "Agenda API",
                version = "1.0.0",
                description = "API REST para gerenciamento de compromissos e tarefas."
        )
)
public class OpenApiConfig {
}
