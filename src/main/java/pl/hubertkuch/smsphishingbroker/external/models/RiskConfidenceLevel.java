package pl.hubertkuch.smsphishingbroker.external.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public enum RiskConfidenceLevel {
    CONFIDENCE_LEVEL_UNSPECIFIED(0),
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    HIGHER(4),
    VERY_HIGH(5),
    EXTREMELY_HIGH(6);

    private final int score;

    RiskConfidenceLevel(int score) {
        this.score = score;
    }

    /**
     * Numeric risk score associated with confidence level.
     * Can be used for weighted averages or risk aggregation.
     */
    public int computeScore() {
        return score;
    }
}
