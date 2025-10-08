package pl.hubertkuch.smsphishingbroker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.hubertkuch.smsphishingbroker.external.LinkClassifier;
import pl.hubertkuch.smsphishingbroker.sms.Sms;
import pl.hubertkuch.smsphishingbroker.utils.LinkEvaluation;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class PhishingDetectionService {

    private static final Logger log = LoggerFactory.getLogger(PhishingDetectionService.class);

    private final LinkClassifier linkClassifier;

    public PhishingDetectionService(LinkClassifier linkClassifier) {
        this.linkClassifier = linkClassifier;
    }

    /**
     * Evaluate all URLs in the SMS message.
     */
    public Mono<List<LinkEvaluation>> evaluate(Sms sms) {
        List<String> urls = sms.getLinks();
        if (urls.isEmpty()) {
            return Mono.just(List.of());
        }

        return Flux.fromIterable(urls)
                .flatMap(this::evaluateUrl)
                .collectList();
    }

    private Mono<LinkEvaluation> evaluateUrl(String url) {
        return linkClassifier.classify(url.toString())
            .map(scores -> new LinkEvaluation(url, scores))
            .onErrorResume(e -> {
                log.warn("Failed to evaluate URL {}: {}", url, e.toString());

                return Mono.just(new LinkEvaluation(url, List.of())); // fail-safe
            });
    }

}