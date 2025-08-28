package de.bytestore.autoconfigure.system;

import de.bytestore.system.SystemConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@Import({SystemConfiguration.class})
public class SystemAutoConfiguration {
}

