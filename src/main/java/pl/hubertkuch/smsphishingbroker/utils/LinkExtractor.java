package pl.hubertkuch.smsphishingbroker.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public class LinkExtractor {
    private static final Pattern URL_PATTERN = Pattern.compile(
            "(https?://[\\w.-]+(?:\\.[\\w\\.-]+)+(?:[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+)?)",
            Pattern.CASE_INSENSITIVE
    );


    public static List<String> extractUrls(String text) {
        List<String> urls = new ArrayList<>();

        if (Objects.isNull(text)) {
            return urls;
        }

        var matcher = URL_PATTERN.matcher(text);

        while (matcher.find()) {
            urls.add(matcher.group());
        }

        return urls;
    }
}
