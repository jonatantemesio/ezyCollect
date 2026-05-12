package com.ezycollect.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI paymentOpenApi() {
        return new OpenAPI().info(new Info()
                .title("EzyCollect Payment API")
                .version("1.0.0")
                .description("Payment processing and webhook management API")
                .contact(new Contact().name("EzyCollect").email("support@ezycollect.local"))
                .license(new License().name("Internal Reference")));
    }
}
