package elementHighLighter;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

@Slf4j
public class HighlightElement {

    private final WebDriver driver;
    private final String backgroundColour;
    private WebElement lastElement;
    private String lastElementOrigColour;

    public HighlightElement(final WebDriver driver, final String backgroundColour) {
        this.driver = driver;
        this.backgroundColour = backgroundColour;
    }

    public WebElement highlight(WebElement newElement) {
        if (lastElement != null) {
            setBackgroundColourOfElement(lastElement, this.lastElementOrigColour);
        }

        lastElement = newElement;

        if (newElement != null) {
            try {
                this.lastElementOrigColour = newElement.getCssValue("backgroundColor");
                setBackgroundColourOfElement(newElement, backgroundColour);
            } catch (StaleElementReferenceException e) {
                log.debug("Skipped highlighting stale element");
            }
        }

        return newElement;
    }

    private void setBackgroundColourOfElement(final WebElement element, final String desiredColour) {
        if (!(driver instanceof JavascriptExecutor jsExecutor)) {
            return;
        }
        try {
            jsExecutor.executeScript("arguments[0].style.backgroundColor=arguments[1]", element, desiredColour);
        } catch (StaleElementReferenceException e) {
            log.debug("Ignored stale element while updating background color");
        } catch (Exception e) {
            log.warn("Error setting background colour of element", e);
        }
    }
}
