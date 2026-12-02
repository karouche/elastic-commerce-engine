package com.elasticcommerceengine.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfiguration {

    @Bean
    OpenAPI elasticCommerceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Elastic Commerce Engine API")
                        .description("Product search, autocomplete, synonym and query-rule management.")
                        .version("v1"));
    }
}
