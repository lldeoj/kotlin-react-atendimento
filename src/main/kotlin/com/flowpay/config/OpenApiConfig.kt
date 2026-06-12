package com.flowpay.config

import io.swagger.v3.oas.models.ExternalDocumentation
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.License
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {
    @Bean
    fun customOpenAPI(): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("FlowPay Distribution API")
                .description("API para criar e distribuir atendimentos entre times")
                .version("0.1.0")
                .contact(Contact().name("FlowPay API Team"))
        )
        .externalDocs(ExternalDocumentation().description("Repository").url("https://example.com"))
}
