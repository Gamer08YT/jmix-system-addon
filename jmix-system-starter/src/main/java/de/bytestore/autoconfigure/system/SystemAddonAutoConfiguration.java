package de.bytestore.autoconfigure.system;

import de.bytestore.system.SystemAddonConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@Import({SystemAddonConfiguration.class})
public class SystemAddonAutoConfiguration {
}

