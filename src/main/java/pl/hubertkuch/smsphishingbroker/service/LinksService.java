package pl.hubertkuch.smsphishingbroker.service;

import org.springframework.stereotype.Service;
import pl.hubertkuch.smsphishingbroker.entities.LinkAction;
import pl.hubertkuch.smsphishingbroker.entities.vo.Link;
import pl.hubertkuch.smsphishingbroker.repository.LinkActionRepository;
import pl.hubertkuch.smsphishingbroker.utils.LinkEvaluation;
import reactor.core.publisher.Mono;

@Service
public final class LinksService {

    private final LinkActionRepository repository;

    public LinksService(LinkActionRepository repository) {
        this.repository = repository;
    }

    public Mono<LinkAction> getCachedAction(Link link) {
        return repository.findById(link.value());
    }

    public Mono<LinkAction> cacheEvaluation(LinkEvaluation eval) {
        return repository.save(LinkAction.of(eval));
    }
}
