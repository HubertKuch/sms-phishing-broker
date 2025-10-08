package pl.hubertkuch.smsphishingbroker.application.routes;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;
import pl.hubertkuch.smsphishingbroker.application.handlers.SmsHandler;

@Configuration
public class SmsRoutes {

    @Bean
    public RouterFunction<ServerResponse> smsRouter(SmsHandler smsHandler) {
        return RouterFunctions.route()
                .POST("/api/sms/receive", smsHandler::receiveSms)
                .POST("/api/sms/command", smsHandler::handleCommand)
                .build();
    }
}
