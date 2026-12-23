package ContextConfig.UI;

import Utils.factory.ExtendedPageFactory;
import jakarta.annotation.PostConstruct;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;

public abstract class BasePage {

    protected WebDriverWait webDriverWait;

    @Autowired
    protected WebDriver driver;

    @PostConstruct
    private void init() {
        ExtendedPageFactory.initElements(driver, this);
        webDriverWait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public WebDriver getDriver() {
        return this.driver;
    }
}
