package de.bytestore.system.configuration;

import de.bytestore.system.components.system.StatisticsCard;
import de.bytestore.system.components.system.StatisticsCardLoader;
import io.jmix.flowui.sys.registration.ComponentRegistration;
import io.jmix.flowui.sys.registration.ComponentRegistrationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for registering the StatisticsCard component in the application context.
 *
 * This class defines a Spring Bean for the {@link ComponentRegistration} of the {@link StatisticsCard}.
 * It utilizes the {@link ComponentRegistrationBuilder} to associate the StatisticsCard with its loader,
 * {@link StatisticsCardLoader}.
 *
 * The bean ensures proper registration and availability of the StatisticsCard component within the
 * application framework, enabling it to be utilized as a UI component.
 */
@Configuration
public class StatisticsCardConfiguration {
    /**
     * Defines a Spring Bean for registering the StatisticsCard component in the application context.
     *
     * This method uses {@link ComponentRegistrationBuilder} to create a {@link ComponentRegistration}
     * instance for the {@link StatisticsCard} component. The registration associates "statisticscard"
     * as the identifier with the {@link StatisticsCardLoader}, enabling the component to be properly
     * configured and loaded within the application framework.
     *
     * @return a {@link ComponentRegistration} instance representing the registered StatisticsCard component
     */
    @Bean
    public ComponentRegistration statisticscard() {
        return ComponentRegistrationBuilder.create(StatisticsCard.class)
                .withComponentLoader("statisticscard", StatisticsCardLoader.class)
                .build();
    }
}
