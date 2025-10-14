
package pl.hubertkuch.smsphishingbroker.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@Import(LinkExtractor.class)
class LinkExtractorTest {
    @Test
    void shouldExtractHttpLink() {
        String text = "Check out this link: http://example.com";
        var links = LinkExtractor.extractUrls(text);
        assertThat(links).containsExactly("http://example.com");
    }

    @Test
    void shouldExtractHttpsLink() {
        String text = "Here is a secure link: https://example.com";
        var links = LinkExtractor.extractUrls(text);
        assertThat(links).containsExactly("https://example.com");
    }

    @Test
    void shouldExtractMultipleLinks() {
        String text = "Look at http://example.com and https://google.com";
        var links = LinkExtractor.extractUrls(text);
        assertThat(links).containsExactlyInAnyOrder("http://example.com", "https://google.com");
    }

    @Test
    void shouldReturnEmptySetWhenNoLinks() {
        String text = "This is a text without any links.";
        var links = LinkExtractor.extractUrls(text);
        assertThat(links).isEmpty();
    }

    @Test
    void shouldExtractLinkWithSubdomain() {
        String text = "Go to https://sub.domain.example.com/path";
        var links = LinkExtractor.extractUrls(text);
        assertThat(links).containsExactly("https://sub.domain.example.com/path");
    }

    @Test
    void shouldExtractLinkWithQueryParameters() {
        String text = "A link with params: http://example.com?q=test&v=1";
        var links = LinkExtractor.extractUrls(text);
        assertThat(links).containsExactly("http://example.com?q=test&v=1");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "Visit www.example.com for more info",
        "Another one: ftp://files.example.com",
        "Invalid link http://",
        "Just text"
    })
    void shouldNotExtractInvalidOrUnsupportedLinks(String text) {
        var links = LinkExtractor.extractUrls(text);
        assertThat(links).isEmpty();
    }

    @Test
    void shouldHandleNullInput() {
        var links = LinkExtractor.extractUrls(null);
        assertThat(links).isEmpty();
    }

    @Test
    void shouldHandleEmptyStringInput() {
        var links = LinkExtractor.extractUrls("");
        assertThat(links).isEmpty();
    }
}
