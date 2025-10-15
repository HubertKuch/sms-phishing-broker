package pl.hubertkuch.smsphishingbroker.utils;

import pl.hubertkuch.smsphishingbroker.entities.vo.Link;
import pl.hubertkuch.smsphishingbroker.external.models.EvaluationScore;
import pl.hubertkuch.smsphishingbroker.external.models.RiskConfidenceLevel;

import java.util.List;
import java.util.Objects;

public record LinkEvaluation(Link link, List<EvaluationScore> scores) {
    /**
     * Compute aggregated RiskConfidenceLevel for this URL.
     * Returns the **the highest confidence** among all scores.
     */
    public RiskConfidenceLevel computeConfidence() {
        return scores.stream()
                .map(EvaluationScore::confidenceLevel)
                .max(RiskConfidenceLevel::compareTo)
                .orElse(RiskConfidenceLevel.CONFIDENCE_LEVEL_UNSPECIFIED);
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof String) return o.equals(link.toString());

        if (!(o instanceof LinkEvaluation that)) return false;

        return Objects.equals(link.value(), that.link.value());
    }
}
