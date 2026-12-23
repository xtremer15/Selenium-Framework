package Steps;

import Pages.LoginPage;
import io.cucumber.java.en.Given;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.Assert;

@Slf4j
public class LoginStep {

    @Autowired
    private LoginPage logPage;

    @Given("i will open the browser")
    public void i_will_open_the_browser() {
        String currentUrl = logPage.getDriver().getCurrentUrl();
        log.info("Browser opened at URL: {}", currentUrl);
        Assert.assertNotNull(currentUrl, "Browser URL should not be null");
    }
}
