package elementHighLighter;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;

/**
 * Highlights the currently active {@link WebElement} by applying a temporary background color
 * via {@link JavascriptExecutor} and restoring the previously highlighted element's original color.
 */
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

    /**
     * Highlights {@code newElement} with the configured background color and restores
     * the previous element's original background color if still attached to the DOM.
     *
     * @param newElement element to highlight (may be {@code null})
     * @return the same {@code newElement} for call chaining
     */
    public WebElement highlight(WebElement newElement) {
        if (lastElement != null) {
            setBackgroundColourOfElement(lastElement, this.lastElementOrigColour);
            lastElement = null;
            lastElementOrigColour = null;
        }

        if (newElement != null) {
            try {
                this.lastElementOrigColour = newElement.getCssValue("backgroundColor");
                this.lastElement = newElement;
                setBackgroundColourOfElement(newElement, backgroundColour);
            } catch (StaleElementReferenceException e) {
                log.debug("Skipped highlighting stale element");
                this.lastElement = null;
                this.lastElementOrigColour = null;
            } catch (WebDriverException e) {
                log.debug("Skipped highlighting element due to WebDriver state: {}", e.getMessage());
                this.lastElement = null;
                this.lastElementOrigColour = null;
            }
        }

        return newElement;
    }

    private void setBackgroundColourOfElement(final WebElement element, final String desiredColour) {
        if (!(driver instanceof JavascriptExecutor jsExecutor)) {
            return;
        }
        try {
            jsExecutor.executeScript(
                    "arguments[0].style.backgroundColor=arguments[1]",
                    element,
                    desiredColour != null ? desiredColour : ""
            );
        } catch (StaleElementReferenceException e) {
            log.debug("Ignored stale element while updating background color");
        } catch (WebDriverException e) {
            log.debug("Ignored WebDriverException while updating element highlight: {}", e.getMessage());
        }
    }
}
