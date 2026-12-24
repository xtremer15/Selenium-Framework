package elementHighLighter;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Reference examples demonstrating direct {@link HighlightElement} usage and automatic
 * Selenium 4 {@link ElementHighlighter} ({@code EventFiringDecorator} + {@code WebDriverListener}) usage.
 */
public class HowToHighlightElementsBeingUsedTest {

    public void simpleHighlightWithDirectClass() {
        WebDriver driver = new ChromeDriver();
        try {
            HighlightElement highlighter = new HighlightElement(driver, "green");
            driver.get("https://testpages.herokuapp.com/styled/index.html");

            highlighter.highlight(driver.findElement(By.id("htmlformtest"))).click();
            pauseToAllowVisibility();

            highlighter.highlight(driver.findElement(By.name("username"))).sendKeys("Bob");
            pauseToAllowVisibility();

            highlighter.highlight(driver.findElement(By.name("comments"))).clear();
            pauseToAllowVisibility();
            driver.findElement(By.name("comments")).sendKeys("These are bob's comments");
            pauseToAllowVisibility();

            final WebElement button = highlighter.highlight(
                    driver.findElements(By.name("submitbutton")).get(1));
            pauseToAllowVisibility();
            button.click();

            Assertions.assertEquals("Bob",
                    new WebDriverWait(driver, Duration.ofSeconds(10))
                            .until(ExpectedConditions.elementToBeClickable(By.id("_valueusername")))
                            .getText());
        } finally {
            driver.quit();
        }
    }

    public void highlightWithEventFiringDecorator() {
        WebDriver driver = ElementHighlighter.decorate(new ChromeDriver(), "pink");
        try {
            driver.get("https://testpages.herokuapp.com/styled/index.html");

            driver.findElement(By.id("htmlformtest")).click();
            pauseToAllowVisibility();

            driver.findElement(By.name("username")).sendKeys("Bob");
            pauseToAllowVisibility();

            driver.findElement(By.name("comments")).clear();
            pauseToAllowVisibility();
            driver.findElement(By.name("comments")).sendKeys("These are bob's comments");
            pauseToAllowVisibility();

            final WebElement button = driver.findElements(By.name("submitbutton")).get(1);
            pauseToAllowVisibility();
            button.click();

            Assertions.assertEquals("Bob",
                    new WebDriverWait(driver, Duration.ofSeconds(10))
                            .until(ExpectedConditions.elementToBeClickable(By.id("_valueusername")))
                            .getText());
        } finally {
            driver.quit();
        }
    }

    private void pauseToAllowVisibility() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
