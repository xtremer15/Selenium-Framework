package ContextConfig.UI;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.time.Duration;

@Slf4j
public class Hooks {

    @Autowired
    private WebDriver webDriver;

    @Value("${ui.baseUrl:https://eviltester.github.io/synchole/collapseable.html}")
    private String uiBaseUrl;

    @Value("${ui.implicitWaitSeconds:10}")
    private long implicitWaitSeconds;

    @Before
    public void setup() {
        log.info("Opening UI base URL: {}", uiBaseUrl);
        webDriver.navigate().to(uiBaseUrl);
        webDriver.manage().window().maximize();
        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWaitSeconds));
    }

    @After
    public void tearDown() {
        if (webDriver != null) {
            log.info("Quitting WebDriver session");
            webDriver.quit();
        }
    }
}
