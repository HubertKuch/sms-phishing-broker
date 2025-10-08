package pl.hubertkuch.smsphishingbroker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.hubertkuch.smsphishingbroker.entities.SmsGateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.GateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import pl.hubertkuch.smsphishingbroker.repository.SmsGateStateRepository;
import reactor.core.publisher.Mono;

@Service
public class SmsGateService {

    private static final Logger log = LoggerFactory.getLogger(SmsGateService.class);

    private final SmsGateStateRepository repository;

    public SmsGateService(SmsGateStateRepository repository) {
        this.repository = repository;
    }

    /**
     * Handle START / STOP commands reactively.
     * START -> ENABLED
     * STOP  -> DISABLED
     */
    public Mono<GateState> handleCommand(PhoneNumber phoneNumber, String command) {
        GateState desiredState = parseCommand(command);

        return repository.findById(phoneNumber.value())
                .defaultIfEmpty(new SmsGateState(phoneNumber.value(), invert(desiredState)))
                .flatMap(state -> {
                    if (state.getState() == desiredState) {
                        log.debug("Gate already {} for {}", desiredState, phoneNumber);
                        return Mono.just(desiredState);
                    }
                    state.setState(desiredState);
                    return repository.save(state)
                            .doOnSuccess(s -> log.info("Gate {} for {}", desiredState, phoneNumber))
                            .map(SmsGateState::getState);
                });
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

    // Utility: inverse state (used for default placeholder)
    private GateState invert(GateState state) {
        return state == GateState.ENABLED ? GateState.DISABLED : GateState.ENABLED;
    }
}
