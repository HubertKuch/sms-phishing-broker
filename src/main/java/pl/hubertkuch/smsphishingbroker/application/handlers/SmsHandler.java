package pl.hubertkuch.smsphishingbroker.application.handlers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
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

    public Mono<ServerResponse> receiveSms(ServerRequest request) {
        return request.bodyToMono(SmsMessage.class)
                .flatMap(smsDeliveryService::processSms)
                .flatMap(delivered -> {
                    if (delivered) {
                        return ServerResponse.ok().build();
                    } else {
                        return ServerResponse.status(HttpStatus.FORBIDDEN).build();
                    }
                });
    }

    public record SmsCommandRequest(String from, String content) {}

    public record GateCommandResult(String command, String state) {}

    public Mono<ServerResponse> handleCommand(ServerRequest request) {
        return request.bodyToMono(SmsCommandRequest.class)
                .flatMap(commandRequest -> {
                    log.info("Handling command {} for {}", commandRequest.content(), commandRequest.from());
                    return smsCommandService.handleCommand(new PhoneNumber(commandRequest.from()), commandRequest.content())
                            .map(savedState -> {
                                log.info("Processed command '{}' for {}", commandRequest.content(), commandRequest.from());
                                return new GateCommandResult(commandRequest.content().toUpperCase(), savedState.result());
                            });
                })
                .flatMap(result -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).bodyValue(result))
                .onErrorResume(IllegalArgumentException.class, e -> {
                    log.warn("Bad request during command handling: {}", e.getMessage());
                    var errorResult = new GateCommandResult("UNKNOWN", "ERROR: " + e.getMessage());
                    return ServerResponse.badRequest().contentType(MediaType.APPLICATION_JSON).bodyValue(errorResult);
                })
                .onErrorResume(e -> {
                    log.error("Unexpected error during command handling", e);
                    var errorResult = new GateCommandResult("UNKNOWN", "INTERNAL_SERVER_ERROR");
                    return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).contentType(MediaType.APPLICATION_JSON).bodyValue(errorResult);
                });
    }
}
