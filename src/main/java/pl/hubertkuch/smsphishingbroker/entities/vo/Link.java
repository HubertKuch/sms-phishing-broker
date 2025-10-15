package pl.hubertkuch.smsphishingbroker.entities.vo;

import org.springframework.lang.NonNull;

import java.io.Serializable;
import java.net.URL;
import java.util.Objects;

public final class Link implements Serializable {
    private final String value;
    private final URL url;

    public Link(@NonNull String value) {
        Objects.requireNonNull(value);
        this.value = value;

        try {
            this.url = new URL(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid URL: " + value, e);
        }
    }

    public String getHost() {
        return url.getHost();
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof String) {
            return obj.equals(value);
        }

        if (obj instanceof Link) {
            return ((Link) obj).value.equals(value);
        }

        return false;
    }
}
