package pl.hubertkuch.smsphishingbroker.converters;


import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import pl.hubertkuch.smsphishingbroker.entities.vo.Link;

@WritingConverter
public class LinkToStringConverter implements Converter<Link, String> {
    @Override
    public String convert(Link source) {
        return source.value();
    }
}
