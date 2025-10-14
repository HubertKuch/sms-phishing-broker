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

    public Mono<SmsGateState> save(SmsGateState smsGateState) {
        return repository.save(smsGateState);
    }

    /**
     * Check if gate is currently enabled for a phone number.
     */
    public Mono<Boolean> isGateEnabled(PhoneNumber phoneNumber) {
        return repository.findById(phoneNumber.value())
                .map(state -> state.getState().equals(GateState.ENABLED))
                .defaultIfEmpty(false);
    }

    public Mono<SmsGateState> enableGate(PhoneNumber sender) {
        return repository.findById(sender.value())
                .defaultIfEmpty(SmsGateState.defaultOfPhone(sender))
                .map(SmsGateState::enable)
                .flatMap(this::save);
    }

    public Mono<SmsGateState> disableGate(PhoneNumber sender) {
        return repository.findById(sender.value())
                .defaultIfEmpty(SmsGateState.defaultOfPhone(sender))
                .map(SmsGateState::disable)
                .flatMap(this::save);
    }
}
