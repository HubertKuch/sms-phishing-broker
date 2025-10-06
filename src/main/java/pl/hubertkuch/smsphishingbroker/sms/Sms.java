package pl.hubertkuch.smsphishingbroker.sms;

import pl.hubertkuch.smsphishingbroker.utils.LinkExtractor;

import java.util.List;

public record Sms(String sender, String recipient, String message) {
    public List<String> getLinks() {
        return LinkExtractor.extractUrls(message);
    }
}
