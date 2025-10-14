package pl.hubertkuch.smsphishingbroker.service;

import org.springframework.stereotype.Service;
import pl.hubertkuch.smsphishingbroker.entities.vo.Link;
import pl.hubertkuch.smsphishingbroker.repository.LinkActionRepository;
import reactor.core.publisher.Mono;

@Service
public final class LinksService {

    private final LinkActionRepository repository;

    public LinksService(LinkActionRepository repository) {
        this.repository = repository;
    }

    public Mono<Boolean> linkAlreadyCached(Link link) {
        return repository.existsByLinkStartingWith(link);
    }
}
