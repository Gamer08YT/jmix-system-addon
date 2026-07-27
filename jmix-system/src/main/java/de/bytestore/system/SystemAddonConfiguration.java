package de.bytestore.system;

import com.vaadin.flow.component.dependency.StyleSheet;
import de.bytestore.system.service.LogBufferService;
import io.jmix.chartsflowui.ChartsFlowuiConfiguration;
import io.jmix.core.annotation.JmixModule;
import io.jmix.core.impl.scanning.AnnotationScanMetadataReaderFactory;
import io.jmix.eclipselink.EclipselinkConfiguration;
import io.jmix.flowui.FlowuiConfiguration;
import io.jmix.flowui.sys.ActionsConfiguration;
import io.jmix.flowui.sys.ViewControllersConfiguration;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.event.EventListener;

import java.util.Collections;

/**
 * SystemConfiguration is the primary configuration class for the "de.bytestore.system" module.
 * It defines bean configurations for view controllers and actions, and specifies various
 * annotations to configure the behavior of the module within a Spring application.
 *
 * The class is annotated with:
 * - {@code @Configuration}: Marks the class as a source of bean definitions.
 * - {@code @ComponentScan}: Enables component scanning within the module's base package.
 * - {@code @ConfigurationPropertiesScan}: Enables scanning for properties configuration.
 * - {@code @JmixModule}: Declares the module dependencies on {@code EclipselinkConfiguration}
 *   and {@code FlowuiConfiguration}.
 * - {@code @PropertySource}: Points to the module's property file at
 *   "classpath:/de/bytestore/system/module.properties".
 *
 * The configuration defines the following beans:
 *
 * 1. {@code system_SystemViewControllers}:
 *    Configures view controllers for the system module. It sets the base package as "de.bytestore.system"
 *    for scanning view annotations and metadata.
 *
 * 2. {@code system_SystemActions}:
 *    Configures actions for the system module. It similarly sets the base package as
 *    "de.bytestore.system" for scanning action annotations and metadata.
 *
 * The beans use {@link ApplicationContext} and {@link AnnotationScanMetadataReaderFactory}
 * to dynamically configure and manage the module's components.
 */
@Configuration
@ComponentScan
@ConfigurationPropertiesScan
@JmixModule(dependsOn = {EclipselinkConfiguration.class, FlowuiConfiguration.class, ChartsFlowuiConfiguration.class}, id = "jmix-system-addon")
@PropertySource(name = "de.bytestore.system", value = "classpath:/de/bytestore/system/module.properties")
@StyleSheet("system/jmix-system.css")
public class SystemAddonConfiguration {

    private final LogBufferService logBufferService;

    public SystemAddonConfiguration(LogBufferService logBufferService) {
        this.logBufferService = logBufferService;
    }

    /**
     * Configures and provides a {@link ViewControllersConfiguration} bean for the "de.bytestore.system" package.
     * This bean is responsible for managing view controllers within the defined base package.
     *
     * @param applicationContext the application context of the Spring application, used to initialize the view controllers.
     * @param metadataReaderFactory the metadata reader factory used for annotation scanning.
     * @return a {@link ViewControllersConfiguration} instance configured for the "de.bytestore.system" package.
     */
    @Bean("system_SystemViewControllers")
    public ViewControllersConfiguration screens(final ApplicationContext applicationContext,
                                                final AnnotationScanMetadataReaderFactory metadataReaderFactory) {
        final ViewControllersConfiguration viewControllers
                = new ViewControllersConfiguration(applicationContext, metadataReaderFactory);
        viewControllers.setBasePackages(Collections.singletonList("de.bytestore.system"));
        return viewControllers;
    }

    /**
     * Configures and provides an {@link ActionsConfiguration} bean for the "de.bytestore.system" package.
     * This bean is responsible for managing actions within the defined base package.
     *
     * @param applicationContext the application context of the Spring application, used to initialize actions.
     * @param metadataReaderFactory the metadata reader factory used for annotation scanning.
     * @return an {@link ActionsConfiguration} instance configured for the "de.bytestore.system" package.
     */
    @Bean("system_SystemActions")
    public ActionsConfiguration actions(final ApplicationContext applicationContext,
                                        final AnnotationScanMetadataReaderFactory metadataReaderFactory) {
        final ActionsConfiguration actions
                = new ActionsConfiguration(applicationContext, metadataReaderFactory);
        actions.setBasePackages(Collections.singletonList("de.bytestore.system"));
        return actions;
    }

    @EventListener
    public void onApplicationStarted(final ApplicationStartedEvent event) {
        logBufferService.startListening();
    }


}
