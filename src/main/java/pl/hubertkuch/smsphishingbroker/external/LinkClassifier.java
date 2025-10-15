package pl.hubertkuch.smsphishingbroker.external;

import jdk.jshell.Snippet;
import pl.hubertkuch.smsphishingbroker.entities.vo.Link;
import pl.hubertkuch.smsphishingbroker.external.models.EvaluationScore;
import pl.hubertkuch.smsphishingbroker.external.models.ThreatType;
import reactor.core.publisher.Mono;

import java.util.List;

public interface LinkClassifier {
    Mono<List<EvaluationScore>> classify(Link link);

    Mono<List<EvaluationScore>> classify(Link link, List<ThreatType> threatTypes);
}
