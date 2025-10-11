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
import pl.hubertkuch.smsphishingbroker.commands.SmsCommandResult;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import pl.hubertkuch.smsphishingbroker.repository.SmsGateStateRepository;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class SmsCommandServiceTest {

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
    private SmsCommandService smsCommandService;

    @Autowired
    private SmsGateStateRepository repository;

    private final PhoneNumber sender = new PhoneNumber("+111222333");

    @BeforeEach
    void setUp() {
        repository.deleteAll().block();
    }

    @Test
    void shouldHandleKnownCommand() {
        String command = "START";

        Mono<SmsCommandResult> result = smsCommandService.handleCommand(sender, command);

        StepVerifier.create(result)
                .assertNext(commandResult -> {
                    assertThat(commandResult.valid()).isTrue();
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnErrorForUnknownCommand() {
        String command = "UNKNOWN";

        Mono<SmsCommandResult> result = smsCommandService.handleCommand(sender, command);

        StepVerifier.create(result)
                .expectError(IllegalArgumentException.class)
                .verify();
    }

    @Test
    void shouldHandleCommandInDifferentCase() {
        String command = "start";

        Mono<SmsCommandResult> result = smsCommandService.handleCommand(sender, command);

        StepVerifier.create(result)
                .assertNext(commandResult -> {
                    assertThat(commandResult.valid()).isTrue();
                })
                .verifyComplete();
    }
}
