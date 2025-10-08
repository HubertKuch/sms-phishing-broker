package pl.hubertkuch.smsphishingbroker.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import pl.hubertkuch.smsphishingbroker.entities.SmsGateState;
import reactor.core.publisher.Mono;

public interface SmsGateStateRepository extends ReactiveCrudRepository<SmsGateState, String> {
    Mono<SmsGateState> findByPhoneNumber(String phoneNumber);
}
