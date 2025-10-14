package pl.hubertkuch.smsphishingbroker.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import pl.hubertkuch.smsphishingbroker.entities.SmsGateState;

public interface SmsGateStateRepository extends ReactiveCrudRepository<SmsGateState, String> {}
