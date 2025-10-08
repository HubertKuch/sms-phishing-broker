package pl.hubertkuch.smsphishingbroker.entities.vo;

import org.springframework.lang.NonNull;

import java.util.regex.Pattern;

public record PhoneNumber(String value) {

    private static final Pattern E164_PATTERN = Pattern.compile("^\\+?[1-9]\\d{1,14}$");

    public PhoneNumber(@NonNull String value) {
        String normalized = value.replaceAll("[^\\d+]", "");
        if (! E164_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Invalid phone number: " + value);
        }
        this.value = normalized;
    }
}
