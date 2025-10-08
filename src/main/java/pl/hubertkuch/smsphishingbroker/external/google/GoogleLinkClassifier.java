package pl.hubertkuch.smsphishingbroker.external.google;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import pl.hubertkuch.smsphishingbroker.configuration.GoogleApisConfiguration;
import pl.hubertkuch.smsphishingbroker.external.LinkClassifier;
import pl.hubertkuch.smsphishingbroker.external.models.RiskConfidenceLevel;

@Service
public class GoogleLinkClassifier implements LinkClassifier {
    private final RestClient restClient;
    private final String BASE_URL = "https://webrisk.googleapis.com/v1eap1:evaluateUri";
    private final GoogleApisConfiguration configuration;

    public GoogleLinkClassifier(GoogleApisConfiguration configuration) {
        restClient = RestClient.create();
        this.configuration = configuration;
    }


    @Override
    public RiskConfidenceLevel classify(String link) {
        throw new RuntimeException("Not implemented");
    }
}

