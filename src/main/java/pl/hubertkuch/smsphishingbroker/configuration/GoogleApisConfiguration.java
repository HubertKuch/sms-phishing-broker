package pl.hubertkuch.smsphishingbroker.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GoogleApisConfiguration {
    @Value("${googleapis.api-key}")
    private String apiKey;
}
