package pl.hubertkuch.smsphishingbroker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.hubertkuch.smsphishingbroker.configuration.GoogleWebRiskProperties;
import pl.hubertkuch.smsphishingbroker.entities.vo.Link;
import pl.hubertkuch.smsphishingbroker.external.LinkClassifier;
import pl.hubertkuch.smsphishingbroker.external.models.EvaluationScore;
import pl.hubertkuch.smsphishingbroker.sms.SmsMessage;
import pl.hubertkuch.smsphishingbroker.utils.LinkEvaluation;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class PhishingDetectionService {

    private static final Logger log = LoggerFactory.getLogger(PhishingDetectionService.class);

    private final LinkClassifier linkClassifier;
    private final GoogleWebRiskProperties configuration;
    private final LinksService linksService;

    public PhishingDetectionService(LinkClassifier linkClassifier, GoogleWebRiskProperties configuration, LinksService linksService) {
        this.linkClassifier = linkClassifier;
        this.configuration = configuration;
        this.linksService = linksService;
    }

    /**
     * Evaluate all URLs in the SMS message.
     */
    public Mono<List<LinkEvaluation>> evaluate(SmsMessage smsMessage) {
        var urls = smsMessage.getLinks();

        if (urls.isEmpty()) {
            return Mono.just(List.of());
        }

        return Flux.fromIterable(urls)
                .flatMap(this::evaluateUrl)
                .collectList();
    }

    public boolean isPhishing(LinkEvaluation linkEvaluation) {
        var confidence = linkEvaluation.computeConfidence();
        var maxAcceptable = configuration.maxAcceptableRisk();

        return confidence.computeScore() > maxAcceptable.computeScore();
    }

    private Mono<LinkEvaluation> evaluateUrl(Link url) {
        return linksService.getCachedAction(url)
                .map(cachedAction -> {
                    log.info("Found cached evaluation for link: {}", url);
                    EvaluationScore score = new EvaluationScore(null, cachedAction.getRiskConfidenceLevel());
                    return new LinkEvaluation(url, List.of(score));
                })
                .switchIfEmpty(
                        linkClassifier.classify(url)
                                .flatMap(scores -> {
                                    LinkEvaluation eval = new LinkEvaluation(url, scores);
                                    return linksService.cacheEvaluation(eval).thenReturn(eval);
                                })
                                .onErrorResume(e -> {
                                    log.warn("Failed to evaluate URL {}: {}", url, e.toString());
                                    return Mono.just(new LinkEvaluation(url, List.of())); // fail-safe
                                })
                );
    }

}