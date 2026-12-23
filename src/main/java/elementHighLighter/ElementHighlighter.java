package elementHighLighter;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsDriver;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.openqa.selenium.support.events.WebDriverListener;

/**
 * Selenium 4 element highlighter backed by {@link EventFiringDecorator} and {@link WebDriverListener}.
 */
public class ElementHighlighter implements WrapsDriver {

    private final WebDriver decoratedDriver;

    public ElementHighlighter(final WebDriver originalDriver, final String desiredBackgroundColour) {
        WebDriverListener listener = new ElementHighlighterListener(originalDriver, desiredBackgroundColour);
        this.decoratedDriver = new EventFiringDecorator<>(listener).decorate(originalDriver);
    }

    public static WebDriver decorate(final WebDriver originalDriver, final String desiredBackgroundColour) {
        return new ElementHighlighter(originalDriver, desiredBackgroundColour).getWrappedDriver();
    }

    @Override
    public WebDriver getWrappedDriver() {
        return decoratedDriver;
    }

    public static final class ElementHighlighterListener implements WebDriverListener {

        private final HighlightElement highlighter;

        public ElementHighlighterListener(WebDriver originalDriver, final String highlightColour) {
            this.highlighter = new HighlightElement(originalDriver, highlightColour);
        }

        @Override
        public void beforeClick(final WebElement element) {
            highlighter.highlight(element);
        }

        @Override
        public void beforeSendKeys(final WebElement element, final CharSequence... keysToSend) {
            highlighter.highlight(element);
        }

        @Override
        public void afterFindElement(final WebDriver driver, final By locator, final WebElement result) {
            highlighter.highlight(result);
        }
    }
}
