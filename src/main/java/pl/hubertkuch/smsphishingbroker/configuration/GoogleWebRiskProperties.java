package pl.hubertkuch.smsphishingbroker.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import org.springframework.lang.NonNull;
import pl.hubertkuch.smsphishingbroker.external.models.RiskConfidenceLevel;
import pl.hubertkuch.smsphishingbroker.external.models.ThreatType;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "google-apis")
public record GoogleWebRiskProperties(
        String apiKey,
        boolean allowScan,
        List<ThreatType> allowedThreats,
        RiskConfidenceLevel maxAcceptableRisk,
        String baseUrl
) {}
