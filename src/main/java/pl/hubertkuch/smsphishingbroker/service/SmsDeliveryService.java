package pl.hubertkuch.smsphishingbroker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.hubertkuch.smsphishingbroker.configuration.AppProperties;
import pl.hubertkuch.smsphishingbroker.entities.LinkAction;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import pl.hubertkuch.smsphishingbroker.sms.SmsMessage;
import pl.hubertkuch.smsphishingbroker.utils.LinkEvaluation;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class SmsDeliveryService {

    private static final Logger log = LoggerFactory.getLogger(SmsDeliveryService.class);

    private final SmsGateService smsGateService;
    private final PhishingDetectionService phishingService;
    private final LinksService linksService;
    private final AppProperties appProperties;

    public SmsDeliveryService(SmsGateService smsCommandService, PhishingDetectionService phishingService, LinksService linksService, AppProperties appProperties) {
        this.smsGateService = smsCommandService;
        this.phishingService = phishingService;
        this.linksService = linksService;
        this.appProperties = appProperties;
    }

    private Mono<Void> cacheLinkIfEnabled(List<LinkEvaluation> eval) {
        if (!appProperties.linksCaching()) return Mono.empty();

        eval.forEach(linksService::cacheEvalIfNotCachedAlready);

        return Mono.empty();
    }

    /**
     * Process an inbound SMS and decide whether to deliver or block.
     */
    public Mono<Boolean> processSms(SmsMessage smsMessage) {
        PhoneNumber sender = smsMessage.senderNumber();

        return smsGateService.isGateEnabled(sender).flatMap(enabled -> {
            if (!enabled) {
                log.info("SMS from {} bypasses phishing check (gate disabled)", sender);
                return Mono.just(true); // deliver
            }

            return phishingService.evaluate(smsMessage)
                    .doOnNext(this::cacheLinkIfEnabled)
                    .map(this::isSafe)
                    .doOnNext(deliver -> log.info(deliver ? "SMS delivered: {}" : "SMS blocked due to phishing: {}", smsMessage.message()));
        });
    }

    /**
     * Determine if SMS is safe based on LinkEvaluation list.
     */
    private boolean isSafe(List<LinkEvaluation> evaluations) {
        return evaluations.stream().noneMatch(phishingService::isPhishing);
    }
}
