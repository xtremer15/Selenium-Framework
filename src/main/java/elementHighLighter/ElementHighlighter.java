package elementHighLighter;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsDriver;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.openqa.selenium.support.events.WebDriverListener;

public class ElementHighlighter implements WrapsDriver {
    private final WebDriver driver;

    public ElementHighlighter(final WebDriver aDriver,
                              final String desiredBackgroundColour) {
        WebDriverListener listener = new ElementHighlighterListener(aDriver, desiredBackgroundColour);
        this.driver = new EventFiringDecorator<>(listener).decorate(aDriver);
    }

    @Override
    public WebDriver getWrappedDriver() {
        return driver;
    }

    public static class ElementHighlighterListener implements WebDriverListener {

        private final HighlightElement highlighter;

        public ElementHighlighterListener(WebDriver driver,
                                          final String highlightColour) {
            highlighter = new HighlightElement(driver, highlightColour);
        }

        @Override
        public void beforeClick(final WebElement element) {
            highlighter.highlight(element);
        }

        @Override
        public void beforeSendKeys(final WebElement element,
                                   final CharSequence... keysToSend) {
            highlighter.highlight(element);
        }

        @Override
        public void afterFindElement(final WebDriver driver,
                                     final By locator,
                                     final WebElement result) {
            highlighter.highlight(result);
        }
    }
}
