package pl.hubertkuch.smsphishingbroker.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import pl.hubertkuch.smsphishingbroker.service.SmsDeliveryService;
import pl.hubertkuch.smsphishingbroker.service.SmsGateService;
import pl.hubertkuch.smsphishingbroker.sms.SmsMessage;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/sms")
public class SmsController {

    private static final Logger log = LoggerFactory.getLogger(SmsController.class);

    private final SmsDeliveryService smsDeliveryService;
    private final SmsGateService smsGateService;

    public SmsController(SmsDeliveryService smsDeliveryService,
                         SmsGateService smsGateService) {
        this.smsDeliveryService = smsDeliveryService;
        this.smsGateService = smsGateService;
    }

    public record SmsProcessingResult(
            boolean delivered,
            String reason
    ) {}

    /**
     * Handle incoming SMS messages in JSON form.
     */
    @PostMapping("/receive")
    public Mono<SmsProcessingResult> receiveSms(@RequestBody SmsMessage sms) {
        return smsDeliveryService.processSms(sms)
                .map(delivered -> delivered
                        ? new SmsProcessingResult(true, "SMS delivered successfully")
                        : new SmsProcessingResult(false, "Blocked due to phishing risk")
                );
    }

    public record GateCommandResult(
            String command,
            String state
    ) {}

    /**
     * Handle gate control commands
     */
    @PostMapping("/command")
    public Mono<GateCommandResult> handleCommand(
            @RequestParam String sender,
            @RequestParam String command
    ) {
        return smsGateService.handleCommand(new PhoneNumber(sender), command)
                .map(state -> {
                    log.info("Processed command '{}' for {}", command, sender);

                    return new GateCommandResult(command.toUpperCase(), state.name());
                })
                .onErrorResume(e -> {
                    log.error("Failed to process command {} for {}", command, sender, e);

                    return Mono.just(new GateCommandResult(command.toUpperCase(), "ERROR"));
                });
    }
}