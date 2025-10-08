package pl.hubertkuch.smsphishingbroker.external.google;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import pl.hubertkuch.smsphishingbroker.configuration.GoogleWebRiskProperties;
import pl.hubertkuch.smsphishingbroker.external.LinkClassifier;
import pl.hubertkuch.smsphishingbroker.external.models.EvaluateUriPayload;
import pl.hubertkuch.smsphishingbroker.external.models.EvaluateUriResponse;
import pl.hubertkuch.smsphishingbroker.external.models.EvaluationScore;
import pl.hubertkuch.smsphishingbroker.external.models.ThreatType;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class GoogleLinkClassifier implements LinkClassifier {
    private static final String BASE_URL = "https://webrisk.googleapis.com/v1eap1:evaluateUri";

    private final WebClient webClient;
    private final GoogleWebRiskProperties configuration;

    public GoogleLinkClassifier(GoogleWebRiskProperties configuration, WebClient.Builder webClientBuilder) {
        this.configuration = configuration;
        this.webClient = webClientBuilder.baseUrl(BASE_URL).build();
    }

    @Override
    public Mono<List<EvaluationScore>> classify(String link) {
        return classify(link, this.configuration.allowedThreats());
    }

    @Override
    public Mono<List<EvaluationScore>> classify(String link, List<ThreatType> threatTypes) {
        var payload = new EvaluateUriPayload(link, configuration.allowScan(), threatTypes);

        return webClient.post()
                .uri(uriBuilder -> uriBuilder.queryParam("key", configuration.apiKey()).build())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .onStatus(status -> ! status.is2xxSuccessful(),
                        response -> response.bodyToMono(String.class)
                                .map(body -> new RuntimeException("Google API returned " + response.statusCode() + ": " + body))
                )
                .bodyToMono(EvaluateUriResponse.class)
                .map(response -> response.scores() != null ? response.scores() : List.of());
    }
}
