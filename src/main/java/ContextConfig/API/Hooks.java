package ContextConfig.API;

import io.cucumber.java.Before;
import io.restassured.RestAssured;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

@Slf4j
public class Hooks {

    @Value("${baseURL:https://fakerapi.it/api/v1/}")
    private String baseURL;

    @Value("${api.basePath:products}")
    private String basePath;

    @Before
    public void setup() {
        log.info("Configuring REST Assured baseURI={} basePath={}", baseURL, basePath);
        RestAssured.baseURI = baseURL;
        RestAssured.basePath = basePath;
    }
}
