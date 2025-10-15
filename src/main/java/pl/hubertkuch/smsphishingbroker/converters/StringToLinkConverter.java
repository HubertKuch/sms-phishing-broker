package pl.hubertkuch.smsphishingbroker.converters;

import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import pl.hubertkuch.smsphishingbroker.entities.vo.Link;

@ReadingConverter
public class StringToLinkConverter implements Converter<String, Link> {
    @Override
    public Link convert(String source) {
        return new Link(source);
    }
}
