package pl.hubertkuch.smsphishingbroker.external.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public enum RiskConfidenceLevel {
    CONFIDENCE_LEVEL_UNSPECIFIED,
    LOW,
    MEDIUM,
    HIGH,
    HIGHER,
    VERY_HIGH,
    EXTREMELY_HIGH
}
