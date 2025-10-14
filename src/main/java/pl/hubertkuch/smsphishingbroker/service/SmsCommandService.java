package pl.hubertkuch.smsphishingbroker.service;

import org.springframework.stereotype.Service;
import pl.hubertkuch.smsphishingbroker.commands.SmsCommandHandler;
import pl.hubertkuch.smsphishingbroker.commands.SmsCommandRegistry;
import pl.hubertkuch.smsphishingbroker.commands.SmsCommandResult;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import reactor.core.publisher.Mono;

@Service
public class SmsCommandService {

    private final SmsCommandRegistry commandRegistry;

    public SmsCommandService(SmsCommandRegistry commandRegistry) {
        this.commandRegistry = commandRegistry;
    }

    /**
     * Handle command defined as `@SmsCommand`
     *
     * @see SmsCommandHandler
     */
    public Mono<SmsCommandResult> handleCommand(PhoneNumber sender, String command) {
        SmsCommandHandler handler = commandRegistry.getHandler(command);

        if (handler == null) {
            return Mono.error(new IllegalArgumentException("Unknown command: " + command));
        }

        return handler.handle(sender);
    }

}
