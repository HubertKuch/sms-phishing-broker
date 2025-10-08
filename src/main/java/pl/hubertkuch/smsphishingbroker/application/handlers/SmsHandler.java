package pl.hubertkuch.smsphishingbroker.application.handlers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import pl.hubertkuch.smsphishingbroker.entities.SmsGateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.GateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import pl.hubertkuch.smsphishingbroker.service.SmsDeliveryService;
import pl.hubertkuch.smsphishingbroker.service.SmsGateService;
import pl.hubertkuch.smsphishingbroker.sms.SmsMessage;
import reactor.core.publisher.Mono;

@Component
public class SmsHandler {

    private static final Logger log = LoggerFactory.getLogger(SmsHandler.class);

    private final SmsDeliveryService smsDeliveryService;
    private final SmsGateService smsGateService;

    public SmsHandler(SmsDeliveryService smsDeliveryService, SmsGateService smsGateService) {
        this.smsDeliveryService = smsDeliveryService;
        this.smsGateService = smsGateService;
    }

    public Mono<GateState[]> availableGateStates() {
        return Mono.just(GateState.values());
    }

    public record SmsProcessingResult(
            Mono<Boolean> delivered,
            Mono<String> reason
    ) {}

    /**
     * Handle incoming SMS messages in JSON form.
     */
    public Mono<ServerResponse> receiveSms(ServerRequest request) {
        return request.bodyToMono(SmsMessage.class)
                .map(smsDeliveryService::processSms)
                .map(delivered -> new SmsProcessingResult(delivered, delivered.map(s -> s ? "SMS delivered successfully" : "Blocked due to phishing risk")))
                .transform(s -> ServerResponse.ok().body(Mono.just(s), SmsProcessingResult.class));
    }

    public record GateCommandResult(
            String command,
            String state
    ) {}

    /**
     * Handle gate control commands.
     * Example: POST /api/sms/command?sender=48700800999&command=START
     */
    public Mono<ServerResponse> handleCommand(ServerRequest request) {
        // Extract query parameters safely
        String sender = request.queryParam("sender")
                .orElseThrow(() -> new IllegalArgumentException("Missing 'sender' parameter"));
        String command = request.queryParam("command")
                .orElseThrow(() -> new IllegalArgumentException("Missing 'command' parameter"));

        return smsGateService.handleCommand(new PhoneNumber(sender), command)
                // Map domain result to response DTO
                .map(commandResult -> {
                    log.info("Processed command '{}' for {}", command, sender);
                    return new GateCommandResult(command.toUpperCase(), commandResult.result());
                })
                .flatMap(result -> ServerResponse.ok().bodyValue(result))
                .onErrorResume(IllegalArgumentException.class, e -> {
                    log.warn("Validation failed for command '{}' from {}", command, sender, e);
                    GateCommandResult errorResult = new GateCommandResult(command.toUpperCase(), "ERROR");
                    return ServerResponse.badRequest().bodyValue(errorResult);
                })
                .onErrorResume(e -> {
                    log.error("Unexpected error processing command '{}' for {}", command, sender, e);
                    GateCommandResult errorResult = new GateCommandResult(command.toUpperCase(), "ERROR");
                    return ServerResponse.badRequest().bodyValue(errorResult);
                });
    }
}