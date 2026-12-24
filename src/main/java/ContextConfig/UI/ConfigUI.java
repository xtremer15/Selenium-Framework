package ContextConfig.UI;

import HTMLElements.Button;
import Pages.CartPage;
import Pages.LoginPage;
import elementHighLighter.ElementHighlighter;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ThreadGuard;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;

import java.awt.*;


@Configuration
@PropertySource("classpath:application.properties")
//@ConditionalOnProperty(name = "ui.runner.enabled", havingValue = "true")
public class ConfigUI {

    @Value("${ui.highlight.enabled:false}")
    private boolean highlightEnabled;

    @Value("${ui.highlight.color:yellow}")
    private String highlightColor;

    @Value("${ui.highlight.onFind:true}")
    private boolean highlightOnFind;

    @Bean(destroyMethod = "")
    @Lazy
    @Scope("cucumber-glue")
    WebDriver webDriver() {
        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        if (highlightEnabled) {
            driver = ElementHighlighter.decorate(driver, highlightColor, highlightOnFind);
        }
        return ThreadGuard.protect(driver);
    }

    @Bean
    @Lazy
    @Scope("cucumber-glue")
    JavascriptExecutor javascriptExecutor() {
        return (JavascriptExecutor) webDriver();
    }


    @Bean
    @Lazy
    @Scope("cucumber-glue")
    LoginPage loginPage() {
        return new LoginPage();
    }


    @Bean
    @Lazy
    @Scope("cucumber-glue")
    Actions actions() {
        return new Actions(webDriver());
    }


    @Bean
    @Lazy
    @Scope("cucumber-glue")
    Button button() {
        return new Button();
    }

    @Bean
    @Lazy
    @Scope("cucumber-glue")
    CartPage cartPage() {
        return new CartPage();
    }

    @Bean
    @Scope("cucumber-glue")
    Robot robot() throws AWTException {
        return new Robot();
    }
}
