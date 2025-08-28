package de.bytestore.system.configuration;

import de.bytestore.system.components.system.StatisticsCard;
import de.bytestore.system.components.system.StatisticsCardLoader;
import io.jmix.flowui.sys.registration.ComponentRegistration;
import io.jmix.flowui.sys.registration.ComponentRegistrationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StatisticsCardConfiguration {
    @Bean
    public ComponentRegistration statisticscard() {
        return ComponentRegistrationBuilder.create(StatisticsCard.class)
                .withComponentLoader("statisticscard", StatisticsCardLoader.class)
                .build();
    }
}
