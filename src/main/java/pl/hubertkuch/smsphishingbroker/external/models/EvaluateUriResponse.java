package pl.hubertkuch.smsphishingbroker.external.models;

import java.util.List;

public record EvaluateUriResponse(List<EvaluationScore> scores) {
}
