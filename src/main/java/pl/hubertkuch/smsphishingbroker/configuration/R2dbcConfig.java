package pl.hubertkuch.smsphishingbroker.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.data.r2dbc.convert.R2dbcCustomConversions;
import org.springframework.data.r2dbc.dialect.PostgresDialect;
import pl.hubertkuch.smsphishingbroker.converters.DatabaseEnum;
import pl.hubertkuch.smsphishingbroker.converters.EnumToStringConverter;
import pl.hubertkuch.smsphishingbroker.converters.StringToEnumConverter;

import java.util.ArrayList;
import java.util.List;


@Configuration
public class R2dbcConfig {

    @Bean
    public R2dbcCustomConversions r2dbcCustomConversions() {
        List<Converter<?, ?>> converters = new ArrayList<>();

        converters.add(new EnumToStringConverter());

        String basePackage = this.getClass().getPackage().getName();

        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(DatabaseEnum.class));

        for (var bd : scanner.findCandidateComponents(basePackage)) {
            try {
                Class<?> clazz = Class.forName(bd.getBeanClassName());
                if (clazz.isEnum()) {
                    @SuppressWarnings({"unchecked", "rawtypes"}) Converter<?, ?> converter = new StringToEnumConverter(clazz);
                    converters.add(converter);
                    System.out.println("Registered R2DBC converter for enum: " + clazz.getSimpleName());
                }
            } catch (ClassNotFoundException e) {
                System.err.println("Could not find class for bean definition: " + bd.getBeanClassName());
            }
        }

        return R2dbcCustomConversions.of(PostgresDialect.INSTANCE, converters);
    }
}