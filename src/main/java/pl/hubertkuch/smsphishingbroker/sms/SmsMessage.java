package pl.hubertkuch.smsphishingbroker.sms;

import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import pl.hubertkuch.smsphishingbroker.utils.LinkExtractor;

import java.util.List;

public record SmsMessage(String sender, String recipient, String message) {
    public List<String> getLinks() {
        return LinkExtractor.extractUrls(message);
    }

    public PhoneNumber senderNumber() {
        return new PhoneNumber(String.valueOf(sender));
    }

    public PhoneNumber recipientNumber() {
        return new PhoneNumber(String.valueOf(recipient));
    }
}
