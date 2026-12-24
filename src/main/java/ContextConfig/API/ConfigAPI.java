package ContextConfig.API;

import Services.Service;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.Scope;


@Configuration
@PropertySource("classpath:application.properties")
public class ConfigAPI {

    @Bean
    @Lazy
    @Scope("cucumber-glue")
    Service service() {
        return new Service();
    }

}
