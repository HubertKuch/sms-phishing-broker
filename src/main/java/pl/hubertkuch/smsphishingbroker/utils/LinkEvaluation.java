package pl.hubertkuch.smsphishingbroker.utils;

import pl.hubertkuch.smsphishingbroker.external.models.EvaluationScore;
import pl.hubertkuch.smsphishingbroker.external.models.RiskConfidenceLevel;

import java.util.List;

public record LinkEvaluation(String link, List<EvaluationScore> scores) {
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

}
