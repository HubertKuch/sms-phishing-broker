package pl.hubertkuch.smsphishingbroker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SmsPhishingBrokerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmsPhishingBrokerApplication.class, args);
    }

}
