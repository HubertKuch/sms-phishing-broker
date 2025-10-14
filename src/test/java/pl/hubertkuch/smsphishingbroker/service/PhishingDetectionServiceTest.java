package pl.hubertkuch.smsphishingbroker.service;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import pl.hubertkuch.smsphishingbroker.sms.SmsMessage;
import pl.hubertkuch.smsphishingbroker.utils.LinkEvaluation;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
class PhishingDetectionServiceTest {

    @Autowired
    private PhishingDetectionService phishingDetectionService;

    @MockBean
    private LinksService linksService;

    static WireMockServer wireMockServer = new WireMockServer(0);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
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
    void shouldReturnEmptyListWhenMessageHasNoLinks() {
        SmsMessage smsMessage = new SmsMessage("from", "to", "message without links");

        Mono<List<LinkEvaluation>> result = phishingDetectionService.evaluate(smsMessage);

        StepVerifier.create(result)
                .assertNext(evaluations -> assertThat(evaluations).isEmpty())
                .verifyComplete();
    }

    @Test
    void shouldEvaluateSingleLinkInMessage() {
        SmsMessage smsMessage = new SmsMessage("from", "to", "message with http://example.com");

        when(linksService.getCachedAction(any())).thenReturn(Mono.empty());
        when(linksService.cacheEvaluation(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        wireMockServer.stubFor(post(urlPathEqualTo("/v1eap1:evaluateUri"))
                .withQueryParam("key", equalTo("test-key"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody("{\"scores\":[{\"threatType\":\"MALWARE\",\"confidenceLevel\":\"HIGH\"}] }")));

        Mono<List<LinkEvaluation>> result = phishingDetectionService.evaluate(smsMessage);

        StepVerifier.create(result)
                .assertNext(evaluations -> {
                    assertThat(evaluations).hasSize(1);
                    assertThat(evaluations.get(0).link().value()).isEqualTo("http://example.com");
                    assertThat(evaluations.get(0).scores()).hasSize(1);
                    assertThat(evaluations.get(0).scores().get(0).threatType().name()).isEqualTo("MALWARE");
                })
                .verifyComplete();
    }
}