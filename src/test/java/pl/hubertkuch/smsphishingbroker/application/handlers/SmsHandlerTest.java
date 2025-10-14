package pl.hubertkuch.smsphishingbroker.application.handlers;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.BodyInserters;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import pl.hubertkuch.smsphishingbroker.sms.SmsMessage;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class SmsHandlerTest {

    @Autowired
    private WebTestClient webTestClient;

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    static WireMockServer wireMockServer = new WireMockServer(0);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.r2dbc.url", () -> String.format("r2dbc:postgresql://%s:%d/%s",
                postgres.getHost(), postgres.getFirstMappedPort(), postgres.getDatabaseName()));
        registry.add("spring.r2dbc.username", postgres::getUsername);
        registry.add("spring.r2dbc.password", postgres::getPassword);
        registry.add("spring.flyway.url", postgres::getJdbcUrl);
        registry.add("spring.flyway.user", postgres::getUsername);
        registry.add("spring.flyway.password", postgres::getPassword);
        registry.add("google-apis.base-url", wireMockServer::baseUrl);
        registry.add("google-apis.api-key", () -> "test-key");
    }

    @BeforeAll
    static void beforeAll() {
        wireMockServer.start();
    }

    @AfterAll
    static void afterAll() {
        wireMockServer.stop();
    }

    @Test
    void shouldReturnOkWhenSmsIsSafe() {
        SmsMessage sms = new SmsMessage("+48999999999", "+48999999992", "message with http://safelink.com");

        wireMockServer.stubFor(post(urlPathEqualTo("/v1eap1:evaluateUri"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody("{\"scores\":[]}")));

        webTestClient.post().uri("/api/sms/receive")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(sms))
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void shouldReturnForbiddenWhenSmsIsPhishing() {
        SmsMessage sms = new SmsMessage("+48999999999", "+48999999992", "message with http://phishinglink.com");

        wireMockServer.stubFor(post(urlPathEqualTo("/v1eap1:evaluateUri"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody("{\"scores\":[{\"threatType\":\"MALWARE\",\"confidenceLevel\":\"HIGH\"}] }")));

        // Enable the gate first
        SmsHandler.SmsCommandRequest command = new SmsHandler.SmsCommandRequest("+48999999999", "START");
        webTestClient.post().uri("/api/sms/command")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(command))
                .exchange()
                .expectStatus().isOk();

        webTestClient.post().uri("/api/sms/receive")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(sms))
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void shouldHandleValidCommand() {
        SmsHandler.SmsCommandRequest command = new SmsHandler.SmsCommandRequest("+48999999999", "START");

        webTestClient.post().uri("/api/sms/command")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(command))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.command").isEqualTo("START")
                .jsonPath("$.state").isEqualTo("ok");
    }
}