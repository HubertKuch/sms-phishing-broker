package pl.hubertkuch.smsphishingbroker.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.lang.NonNull;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app-internals")
public record AppProperties(@NonNull @DefaultValue("true") Boolean linksCaching) {
}
