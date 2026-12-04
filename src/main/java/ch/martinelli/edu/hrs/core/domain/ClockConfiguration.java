package ch.martinelli.edu.hrs.core.domain;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration(proxyBeanMethods = false)
public class ClockConfiguration {

    /**
     * The hotel's time zone decides what today is (OQ-012).
     */
    public static final ZoneId HOTEL_ZONE = ZoneId.of("Europe/Zurich");

    @Bean
    Clock clock() {
        return Clock.system(HOTEL_ZONE);
    }
}
