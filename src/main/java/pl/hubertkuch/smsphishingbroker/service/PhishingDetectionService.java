package pl.hubertkuch.smsphishingbroker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.hubertkuch.smsphishingbroker.configuration.GoogleWebRiskProperties;
import pl.hubertkuch.smsphishingbroker.entities.vo.Link;
import pl.hubertkuch.smsphishingbroker.external.LinkClassifier;
import pl.hubertkuch.smsphishingbroker.external.models.RiskConfidenceLevel;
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

    public PhishingDetectionService(LinkClassifier linkClassifier, GoogleWebRiskProperties configuration) {
        this.linkClassifier = linkClassifier;
        this.configuration = configuration;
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
        return linkClassifier.classify(url)
            .map(scores -> new LinkEvaluation(url, scores))
            .onErrorResume(e -> {
                log.warn("Failed to evaluate URL {}: {}", url, e.toString());

                return Mono.just(new LinkEvaluation(url, List.of())); // fail-safe
            });
    }

}