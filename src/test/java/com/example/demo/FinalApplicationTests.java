package com.example.demo;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FinalApplicationTests {

    @Autowired
    private TestRestTemplate http;

    @Test
    void contextLoads() {
    }

    @Test
    void servesSwaggerUiAndOpenApi() {
        assertThat(http.getForObject("/swagger-ui.html", String.class)).contains("Swagger UI");
        JsonNode paths = http.getForObject("/v3/api-docs", JsonNode.class).path("paths");
        assertThat(paths.size()).isEqualTo(32);
        assertThat(paths.path("/wallet/state_history").has("get")).isTrue();
        assertThat(paths.path("/exchange/full_information/{code}").has("get")).isTrue();
        assertThat(paths.path("/metal_exchange/full_information").has("get")).isTrue();
    }
}
