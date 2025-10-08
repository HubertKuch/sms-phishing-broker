package pl.hubertkuch.smsphishingbroker.external;

import pl.hubertkuch.smsphishingbroker.external.models.RiskConfidenceLevel;

public interface LinkClassifier {
    RiskConfidenceLevel classify(String link);
}
