package pl.hubertkuch.smsphishingbroker.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import pl.hubertkuch.smsphishingbroker.entities.vo.GateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import pl.hubertkuch.smsphishingbroker.repository.SmsGateStateRepository;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class SmsGateServiceTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.r2dbc.url", () -> String.format("r2dbc:postgresql://%s:%d/%s",
                postgres.getHost(), postgres.getFirstMappedPort(), postgres.getDatabaseName()));
        registry.add("spring.r2dbc.username", postgres::getUsername);
        registry.add("spring.r2dbc.password", postgres::getPassword);
        registry.add("spring.flyway.url", postgres::getJdbcUrl);
        registry.add("spring.flyway.user", postgres::getUsername);
        registry.add("spring.flyway.password", postgres::getPassword);
    }

    @Autowired
    private SmsGateService smsGateService;

    @Autowired
    private SmsGateStateRepository repository;

    private final PhoneNumber phoneNumber = new PhoneNumber("+1234567890");

    @BeforeEach
    void setUp() {
        repository.deleteAll().block();
    }

    @Test
    void shouldReturnFalseWhenGateStateNotFound() {
        Mono<Boolean> result = smsGateService.isGateEnabled(phoneNumber);

        StepVerifier.create(result)
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    void shouldEnableAndDisableGate() {
        StepVerifier.create(smsGateService.enableGate(phoneNumber))
                .assertNext(state -> {
                    assertThat(state.getState()).isEqualTo(GateState.ENABLED);
                    assertThat(state.getPhoneNumber()).isEqualTo(phoneNumber.value());
                })
                .verifyComplete();

        StepVerifier.create(smsGateService.isGateEnabled(phoneNumber))
                .expectNext(true)
                .verifyComplete();

        StepVerifier.create(smsGateService.disableGate(phoneNumber))
                .assertNext(state -> {
                    assertThat(state.getState()).isEqualTo(GateState.DISABLED);
                })
                .verifyComplete();

        StepVerifier.create(smsGateService.isGateEnabled(phoneNumber))
                .expectNext(false)
                .verifyComplete();
    }
}