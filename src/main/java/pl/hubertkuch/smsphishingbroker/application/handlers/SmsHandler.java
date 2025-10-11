package pl.hubertkuch.smsphishingbroker.application.handlers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import pl.hubertkuch.smsphishingbroker.entities.vo.GateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import pl.hubertkuch.smsphishingbroker.service.SmsCommandService;
import pl.hubertkuch.smsphishingbroker.service.SmsDeliveryService;
import pl.hubertkuch.smsphishingbroker.sms.SmsMessage;
import reactor.core.publisher.Mono;

@Component
public class SmsHandler {

    private static final Logger log = LoggerFactory.getLogger(SmsHandler.class);

    private final SmsDeliveryService smsDeliveryService;
    private final SmsCommandService smsCommandService;

    public SmsHandler(SmsDeliveryService smsDeliveryService, SmsCommandService smsCommandService) {
        this.smsDeliveryService = smsDeliveryService;
        this.smsCommandService = smsCommandService;
    }

    public Mono<GateState[]> availableGateStates() {
        return Mono.just(GateState.values());
    }

    public record SmsProcessingResult(Boolean delivered, String reason
    ) {}

    /**
     * Handle incoming SMS messages in JSON form.
     */
    public Mono<ServerResponse> receiveSms(ServerRequest request) {
        return request.bodyToMono(SmsMessage.class).flatMap(smsDeliveryService::processSms).map(delivered -> {
            String reason = delivered ? "SMS delivered successfully" : "Blocked due to phishing risk";
            return new SmsProcessingResult(delivered, reason);
        }).flatMap(result -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).bodyValue(result));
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
        return Mono.just(request).flatMap(req -> {
                    var sender = req.queryParam("sender").orElse(null);
                    var command = req.queryParam("command").orElse(null);
                    log.info("Handling command {} for {}", command, sender);

                    if (sender == null || command == null) {
                        return Mono.error(new IllegalArgumentException("Missing 'sender' or 'command' parameter"));
                    }

                    return smsCommandService.handleCommand(new PhoneNumber(sender), command).map(savedState -> {
                        log.info("Processed command '{}' for {}", command, sender);
                        return new GateCommandResult(command.toUpperCase(), savedState.result());
                    });
                }).flatMap(result -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).bodyValue(result))
                .onErrorResume(IllegalArgumentException.class, e -> {
                    log.warn("Bad request during command handling: {}", e.getMessage());
                    var errorResult = new GateCommandResult("UNKNOWN", "ERROR: " + e.getMessage());
                    return ServerResponse.badRequest().contentType(MediaType.APPLICATION_JSON).bodyValue(errorResult);
                })
                .onErrorResume(e -> {
                    log.error("Unexpected error during command handling", e);
                    var errorResult = new GateCommandResult("UNKNOWN", "INTERNAL_SERVER_ERROR");
                    return ServerResponse.status(500).contentType(MediaType.APPLICATION_JSON).bodyValue(errorResult);
                });
    }
}