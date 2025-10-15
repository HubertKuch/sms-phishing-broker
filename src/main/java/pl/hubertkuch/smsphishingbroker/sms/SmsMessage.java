package pl.hubertkuch.smsphishingbroker.sms;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.data.annotation.Transient;
import pl.hubertkuch.smsphishingbroker.entities.vo.Link;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
import pl.hubertkuch.smsphishingbroker.utils.LinkExtractor;

import java.util.List;

public record SmsMessage(String sender, String recipient, String message) {
    @JsonIgnore
    public List<Link> getLinks() {
        return LinkExtractor.extractUrls(message).stream().map(Link::new).toList();
    }

    public PhoneNumber senderNumber() {
        return new PhoneNumber(String.valueOf(sender));
    }

    public PhoneNumber recipientNumber() {
        return new PhoneNumber(String.valueOf(recipient));
    }
}
