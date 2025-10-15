package pl.hubertkuch.smsphishingbroker.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import pl.hubertkuch.smsphishingbroker.entities.LinkAction;
import pl.hubertkuch.smsphishingbroker.entities.vo.Link;
import reactor.core.publisher.Mono;

public interface LinkActionRepository extends ReactiveCrudRepository<LinkAction, String> {
    Mono<Boolean> existsByLinkStartingWith(Link hostnameLink);
}
