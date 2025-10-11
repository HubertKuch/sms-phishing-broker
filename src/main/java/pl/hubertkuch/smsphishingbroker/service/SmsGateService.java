package pl.hubertkuch.smsphishingbroker.service;

import org.springframework.stereotype.Service;
import pl.hubertkuch.smsphishingbroker.entities.SmsGateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.GateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import pl.hubertkuch.smsphishingbroker.repository.SmsGateStateRepository;
import reactor.core.publisher.Mono;

@Service
public class SmsGateService {

    private final SmsGateStateRepository repository;

    public SmsGateService(SmsGateStateRepository repository) {
        this.repository = repository;
    }

    /**
     * Check if gate is currently enabled for a phone number.
     */
    public Mono<Boolean> isGateEnabled(PhoneNumber phoneNumber) {
        return repository.findById(phoneNumber.value())
                .map(state -> state.getState() == GateState.ENABLED)
                .defaultIfEmpty(false);
    }

    public Mono<SmsGateState> enableGate(PhoneNumber sender) {
        return repository.findById(sender.value()).map(SmsGateState::enable);
    }

    public Mono<SmsGateState> disableGate(PhoneNumber sender) {
        return repository.findById(sender.value()).map(SmsGateState::disable);
    }
}
