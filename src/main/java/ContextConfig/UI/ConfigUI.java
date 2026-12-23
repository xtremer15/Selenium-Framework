package ContextConfig.UI;

import Pages.CartPage;
import Pages.LoginPage;
import elementHighLighter.ElementHighlighter;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ThreadGuard;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.Scope;

@Configuration
@PropertySource("classpath:application.properties")
public class ConfigUI {

    @Value("${ui.headless:false}")
    private boolean headless;

    @Value("${ui.highlight.enabled:false}")
    private boolean highlightEnabled;

    @Value("${ui.highlight.color:yellow}")
    private String highlightColor;

    @Bean
    @Lazy
    @Scope("cucumber-glue")
    public ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        options.setAcceptInsecureCerts(true);
        options.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.ACCEPT_AND_NOTIFY);
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        return options;
    }

    @Bean
    @Lazy
    @Scope("cucumber-glue")
    public WebDriver webDriver(ChromeOptions chromeOptions) {
        // Selenium 4 built-in Selenium Manager automatically resolves ChromeDriver
        WebDriver driver = ThreadGuard.protect(new ChromeDriver(chromeOptions));
        if (highlightEnabled) {
            driver = ElementHighlighter.decorate(driver, highlightColor);
        }
        return driver;
    }

    @Bean
    @Lazy
    @Scope("cucumber-glue")
    public JavascriptExecutor javascriptExecutor(WebDriver webDriver) {
        return (JavascriptExecutor) webDriver;
    }

    @Bean
    @Lazy
    @Scope("cucumber-glue")
    public Actions actions(WebDriver webDriver) {
        return new Actions(webDriver);
    }

    @Bean
    @Lazy
    @Scope("cucumber-glue")
    public LoginPage loginPage() {
        return new LoginPage();
    }

    @Bean
    @Lazy
    @Scope("cucumber-glue")
    public CartPage cartPage() {
        return new CartPage();
    }
}
