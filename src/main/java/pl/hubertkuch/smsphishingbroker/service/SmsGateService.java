package pl.hubertkuch.smsphishingbroker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.hubertkuch.smsphishingbroker.commands.SmsCommandHandler;
import pl.hubertkuch.smsphishingbroker.commands.SmsCommandRegistry;
import pl.hubertkuch.smsphishingbroker.commands.SmsCommandResult;
import pl.hubertkuch.smsphishingbroker.entities.SmsGateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.GateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import pl.hubertkuch.smsphishingbroker.repository.SmsGateStateRepository;
import reactor.core.publisher.Mono;

@Service
public class SmsGateService {

    private static final Logger log = LoggerFactory.getLogger(SmsGateService.class);
    private final SmsCommandRegistry commandRegistry;

    private final SmsGateStateRepository repository;

    public SmsGateService(SmsCommandRegistry commandRegistry, SmsGateStateRepository repository) {
        this.commandRegistry = commandRegistry;
        this.repository = repository;
    }

    /**
     * Handle START / STOP commands reactively.
     * START -> ENABLED
     * STOP  -> DISABLED
     */
    public Mono<SmsCommandResult> handleCommand(PhoneNumber sender, String command) {
        SmsCommandHandler handler = commandRegistry.getHandler(command);

        if (handler == null) {
            return Mono.error(new IllegalArgumentException("Unknown command: " + command));
        }

        return handler.handle(sender);
    }

    /**
     * Check if gate is currently enabled for a phone number.
     */
    public Mono<Boolean> isGateEnabled(PhoneNumber phoneNumber) {
        return repository.findById(phoneNumber.value())
                .map(state -> state.getState() == GateState.ENABLED)
                .defaultIfEmpty(false);
    }

    // Parse START / STOP to GateState
    private GateState parseCommand(String command) {
        String cmd = command == null ? "" : command.trim().toUpperCase();
        return switch (cmd) {
            case "START" -> GateState.ENABLED;
            case "STOP"  -> GateState.DISABLED;
            default -> throw new IllegalArgumentException("Unknown command: " + command);
        };
    }

    private GateState invert(GateState state) {
        return state == GateState.ENABLED ? GateState.DISABLED : GateState.ENABLED;
    }

    public Mono<SmsGateState> enableGate(PhoneNumber sender) {
        return repository.findById(sender.value()).map(SmsGateState::enable);
    }

    public Mono<SmsGateState> disableGate(PhoneNumber sender) {
        return repository.findById(sender.value()).map(SmsGateState::disable);
    }
}
