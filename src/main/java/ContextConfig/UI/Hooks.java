package ContextConfig.UI;


import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;

import java.time.Duration;

public class Hooks {
    @Autowired
    @Lazy
    WebDriver webDriver;

    @Before("@ui")
    public void setup() {
//        webDriver.navigate().to("https://www.advantageonlineshopping.com/#/");
        webDriver.navigate().to("https://eviltester.github.io/synchole/collapseable.html");
        webDriver.manage().window().maximize();
        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
    }

    public void chromeCapabilities() {

        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setBrowserName("chrome");
        capabilities.getCapabilityNames();
        capabilities.setAcceptInsecureCerts(true);
    }

    public void chromeOptions() {
        ChromeOptions chromeOptions = new ChromeOptions();
        chromeOptions.setPageLoadStrategy(PageLoadStrategy.EAGER);
        chromeOptions.setAcceptInsecureCerts(true);
        chromeOptions.getPlatformName();
        chromeOptions.getBrowserName();
        chromeOptions.getBrowserVersion();
        chromeOptions.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.ACCEPT_AND_NOTIFY);
    }

    @After("@ui")
    public void Quit() {
        if (webDriver != null) {
            webDriver.quit();
        }
    }
}
