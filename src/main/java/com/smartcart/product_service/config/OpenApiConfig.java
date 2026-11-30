
package com.smartcart.product_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI productServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SmartCart Product Service API")
                        .description("""
                                REST API responsible for managing the SmartCart
                                product catalog and providing product details
                                required during checkout.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("SmartCart")));
    }
}