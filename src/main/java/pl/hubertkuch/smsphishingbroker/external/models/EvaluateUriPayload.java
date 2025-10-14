package pl.hubertkuch.smsphishingbroker.external.models;

import java.util.List;

public record EvaluateUriPayload(
        String uri,
        boolean allowScan,
        List<ThreatType> threatTypes
) {
}
