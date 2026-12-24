package elementHighLighter;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsDriver;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.openqa.selenium.support.events.WebDriverListener;

/**
 * Selenium 4 element highlighter backed by {@link EventFiringDecorator} and {@link WebDriverListener}.
 * Decorates a {@link WebDriver} so interacted (and optionally located) elements are highlighted
 * automatically without mutating test code.
 */
public class ElementHighlighter implements WrapsDriver {

    private final WebDriver decoratedDriver;

    /**
     * Wraps {@code originalDriver} with a highlighter listener that highlights elements on
     * {@code findElement}, {@code click}, {@code sendKeys}, and {@code clear}.
     *
     * @param originalDriver          the underlying {@link WebDriver} to decorate
     * @param desiredBackgroundColour CSS background color used for highlighting (e.g. {@code "yellow"}, {@code "pink"})
     */
    public ElementHighlighter(final WebDriver originalDriver, final String desiredBackgroundColour) {
        this(originalDriver, desiredBackgroundColour, true);
    }

    /**
     * Wraps {@code originalDriver} with a highlighter listener with configurable find-time highlighting.
     *
     * @param originalDriver          the underlying {@link WebDriver} to decorate
     * @param desiredBackgroundColour CSS background color used for highlighting
     * @param highlightOnFind         if {@code true}, also highlights elements on {@code afterFindElement};
     *                                set to {@code false} to highlight only on click/sendKeys/clear
     */
    public ElementHighlighter(final WebDriver originalDriver,
                              final String desiredBackgroundColour,
                              final boolean highlightOnFind) {
        WebDriverListener listener = new ElementHighlighterListener(
                originalDriver,
                desiredBackgroundColour,
                highlightOnFind
        );
        this.decoratedDriver = new EventFiringDecorator<>(listener).decorate(originalDriver);
    }

    /**
     * Convenience factory returning the decorated {@link WebDriver} directly.
     */
    public static WebDriver decorate(final WebDriver originalDriver, final String desiredBackgroundColour) {
        return new ElementHighlighter(originalDriver, desiredBackgroundColour).getWrappedDriver();
    }

    /**
     * Convenience factory returning the decorated {@link WebDriver} directly with configurable find highlighting.
     */
    public static WebDriver decorate(final WebDriver originalDriver,
                                     final String desiredBackgroundColour,
                                     final boolean highlightOnFind) {
        return new ElementHighlighter(originalDriver, desiredBackgroundColour, highlightOnFind).getWrappedDriver();
    }

    @Override
    public WebDriver getWrappedDriver() {
        return decoratedDriver;
    }

    /**
     * Public {@link WebDriverListener} implementation required by Selenium 4's {@link EventFiringDecorator}.
     */
    public static final class ElementHighlighterListener implements WebDriverListener {

        private final HighlightElement highlighter;
        private final boolean highlightOnFind;

        public ElementHighlighterListener(final WebDriver driver, final String highlightColour) {
            this(driver, highlightColour, true);
        }

        public ElementHighlighterListener(final WebDriver driver,
                                          final String highlightColour,
                                          final boolean highlightOnFind) {
            this.highlighter = new HighlightElement(driver, highlightColour);
            this.highlightOnFind = highlightOnFind;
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
        public void beforeClear(final WebElement element) {
            highlighter.highlight(element);
        }

        @Override
        public void afterFindElement(final WebDriver driver, final By locator, final WebElement result) {
            if (highlightOnFind) {
                highlighter.highlight(result);
            }
        }
    }
}
