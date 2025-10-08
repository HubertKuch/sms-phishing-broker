package pl.hubertkuch.smsphishingbroker.commands.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pl.hubertkuch.smsphishingbroker.annotations.SmsCommand;
import pl.hubertkuch.smsphishingbroker.commands.SmsCommandHandler;
import pl.hubertkuch.smsphishingbroker.commands.SmsCommandResult;
import pl.hubertkuch.smsphishingbroker.entities.SmsGateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import pl.hubertkuch.smsphishingbroker.service.SmsGateService;
import reactor.core.publisher.Mono;

@Component
@SmsCommand(identifier = "STOP")
public class StopCommandHandler implements SmsCommandHandler {

    private static final Logger log = LoggerFactory.getLogger(StartCommandHandler.class);
    private final SmsGateService gateService;

    public StopCommandHandler(SmsGateService gateService) {
        this.gateService = gateService;
    }

    @Override
    public Mono<SmsCommandResult> handle(PhoneNumber sender) {
        return gateService.enableGate(sender)
                .map(SmsGateState::disable)
                .map(smsGateState -> SmsCommandResult.ok())
                .onErrorResume(throwable -> {
                    log.error("Error while trying to start sms", throwable);

                    return Mono.just(SmsCommandResult.bad(throwable.getMessage()));
                });
    }
}
