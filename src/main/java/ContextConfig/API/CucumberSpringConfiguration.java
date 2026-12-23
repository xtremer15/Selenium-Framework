package ContextConfig.API;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.test.context.ContextConfiguration;

@ContextConfiguration(classes = {ConfigAPI.class})
@CucumberContextConfiguration
public class CucumberSpringConfiguration {

}
