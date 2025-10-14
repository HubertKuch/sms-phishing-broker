package pl.hubertkuch.smsphishingbroker.commands;

import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import reactor.core.publisher.Mono;

public interface SmsCommandHandler {
    Mono<SmsCommandResult> handle(PhoneNumber sender);
}