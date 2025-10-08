package pl.hubertkuch.smsphishingbroker.commands;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import pl.hubertkuch.smsphishingbroker.annotations.SmsCommand;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SmsCommandRegistry {

    private final Map<String, SmsCommandHandler> handlers = new ConcurrentHashMap<>();

    public SmsCommandRegistry(ApplicationContext context) {
        Map<String, Object> beans = context.getBeansWithAnnotation(SmsCommand.class);
        beans.values().forEach(bean -> {
            SmsCommand annotation = bean.getClass().getAnnotation(SmsCommand.class);
            handlers.put(annotation.identifier().toUpperCase(), (SmsCommandHandler) bean);
        });
    }

    public SmsCommandHandler getHandler(String message) {
        return handlers.get(message.toUpperCase());
    }
}
