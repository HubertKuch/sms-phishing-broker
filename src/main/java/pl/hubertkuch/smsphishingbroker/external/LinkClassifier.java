package pl.hubertkuch.smsphishingbroker.external;

import pl.hubertkuch.smsphishingbroker.external.models.EvaluationScore;
import pl.hubertkuch.smsphishingbroker.external.models.ThreatType;
import reactor.core.publisher.Mono;

import java.util.List;

public interface LinkClassifier {
    Mono<List<EvaluationScore>> classify(String link);

    Mono<List<EvaluationScore>> classify(String link, List<ThreatType> threatTypes);
}
