package Utils.WrapperWebElementImpl;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.NotFoundException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.pagefactory.ElementLocator;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class WrapperWebElementImpl implements WrapperWebElement {

    private static final long DEFAULT_TIMEOUT_SECONDS = 10L;
    private static final long DEFAULT_POLLING_MILLIS = 500L;

    protected WebElement element;
    protected By by;
    protected WebDriver driver;
    protected ElementLocator locator;

    public WrapperWebElementImpl(final WebDriver driver, final WebElement element, final By by, final ElementLocator locator) {
        this.driver = driver;
        this.element = element;
        this.by = by;
        this.locator = locator;
    }

    @Override
    public void click() {
        waitUntilClickable();
        getElement().click();
    }

    @Override
    public void jsClick() {
        ((JavascriptExecutor) getDriver()).executeScript(
                "arguments[0].scrollIntoView(true);arguments[0].click();",
                getElement()
        );
    }

    @Override
    public void submit() {
        waitUntilPresent();
        getElement().submit();
    }

    @Override
    public void sendKeys(CharSequence... textToSet) {
        waitUntilPresent();
        getElement().sendKeys(textToSet);
        StringBuilder keys = new StringBuilder();
        for (CharSequence key : textToSet) {
            if (key instanceof Keys k) {
                if (!keys.isEmpty()) {
                    keys.append(" + ");
                }
                keys.append("Key.").append(k.name());
            } else {
                keys.append(key);
            }
        }
        log.debug("Sending text/keys {{}} to element {}", keys, elementLocator());
    }

    @Override
    public void sendKeybyKey(String textToSet) {
        sendKeybyKey(200L, textToSet);
    }

    @Override
    public void sendKeybyKey(long timegapMillis, String textToSet) {
        waitUntilPresent();
        Arrays.stream(textToSet.split("")).forEach(str -> {
            getElement().sendKeys(str);
            pause(timegapMillis);
        });
    }

    @Override
    public void clear() {
        waitUntilPresent();
        getElement().clear();
    }

    @Override
    public String getTagName() {
        waitUntilPresent();
        return getElement().getTagName();
    }

    @Override
    public String getAttribute(String attr) {
        waitUntilPresent();
        return getElement().getAttribute(attr);
    }

    @Override
    public String getDomProperty(String name) {
        waitUntilPresent();
        return getElement().getDomProperty(name);
    }

    @Override
    public String getDomAttribute(String name) {
        waitUntilPresent();
        return getElement().getDomAttribute(name);
    }

    @Override
    public String getAriaRole() {
        waitUntilPresent();
        return getElement().getAriaRole();
    }

    @Override
    public String getAccessibleName() {
        waitUntilPresent();
        return getElement().getAccessibleName();
    }

    @Override
    public SearchContext getShadowRoot() {
        waitUntilPresent();
        return getElement().getShadowRoot();
    }

    @Override
    public boolean isSelected() {
        waitUntilPresent();
        return getElement().isSelected();
    }

    @Override
    public boolean isEnabled() {
        waitUntilPresent();
        return getElement().isEnabled();
    }

    @Override
    public String getText() {
        waitUntilPresent();
        String text = getElement().getText();
        if (text.isEmpty()) {
            pause(500L);
            text = getElement().getText();
        }
        return text;
    }

    @Override
    public List<WebElement> findElements(By by) {
        log.debug("Finding element list with locator {{}}", by);
        return getElement().findElements(by);
    }

    @Override
    public WebElement findElement(By by) {
        log.debug("Finding element with locator {{}}", by);
        return getElement().findElement(by);
    }

    @Override
    public String getTextContent() {
        waitUntilPresent();
        String text = getElement().getDomProperty("textContent");
        log.debug("Element text content is {{}} {}", text, elementLocator());
        return text;
    }

    @Override
    public List<WrapperWebElement> findAllBy(By by) {
        waitUntilPresent();
        return findElements(by).stream()
                .map(child -> new WrapperWebElementImpl(driver, child, by, locator))
                .collect(Collectors.toList());
    }

    @Override
    public WrapperWebElement findBy(By by) {
        waitUntilPresent();
        return new WrapperWebElementImpl(driver, findElement(by), by, locator);
    }

    @Override
    public boolean isDisplayed() {
        waitUntilPresent();
        boolean displayed = getElement().isDisplayed();
        log.debug("Element is displayed {{}} {}", displayed, elementLocator());
        return displayed;
    }

    @Override
    public Point getLocation() {
        waitUntilPresent();
        Point point = getElement().getLocation();
        log.debug("Element point X,Y {{}} {}", point, elementLocator());
        return point;
    }

    @Override
    public Dimension getSize() {
        waitUntilPresent();
        Dimension dimension = getElement().getSize();
        log.debug("Element width,height {{}} {}", dimension, elementLocator());
        return dimension;
    }

    @Override
    public Rectangle getRect() {
        waitUntilPresent();
        Rectangle rect = getElement().getRect();
        log.debug("Element x,y {{}} and width,height {{}} {}", rect.getPoint(), rect.getDimension(), elementLocator());
        return rect;
    }

    @Override
    public String getCssValue(String css) {
        waitUntilPresent();
        String cssValue = getElement().getCssValue(css);
        log.debug("Element CSS value is {{}} {}", cssValue, elementLocator());
        return cssValue;
    }

    @Override
    public void highlight() {
        ((JavascriptExecutor) getDriver()).executeScript(
                "arguments[0].style.outline='2px solid #ff4081';",
                getElement()
        );
    }

    @Override
    public void scrollIntoView() {
        waitUntilPresent();
        log.debug("Scrolling element into view {}", elementLocator());
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].scrollIntoView(true);", getElement());
    }

    @Override
    public void refresh() {
        ((JavascriptExecutor) getDriver()).executeScript(
                """
                const tracker = arguments[0]._valueTracker;
                if (tracker) {
                    tracker.setValue('');
                }
                arguments[0].dispatchEvent(new Event('change', { bubbles: true }));
                """,
                getElement()
        );
    }

    @Override
    public <X> X getScreenshotAs(OutputType<X> outputType) throws WebDriverException {
        log.debug("Taking element screenshot {}", elementLocator());
        return getElement().getScreenshotAs(outputType);
    }

    @Override
    public WebDriverWait waitForCondition() {
        return waitForCondition(DEFAULT_TIMEOUT_SECONDS);
    }

    @Override
    public WebDriverWait waitForCondition(long timeOutInSeconds) {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(timeOutInSeconds));
    }

    @Override
    public FluentWait<WebDriver> fluentWait() {
        return fluentWait((int) DEFAULT_TIMEOUT_SECONDS, (int) DEFAULT_POLLING_MILLIS);
    }

    @Override
    public FluentWait<WebDriver> fluentWait(int timeoutSeconds, int pollingMillis) {
        return new FluentWait<>(getDriver())
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofMillis(pollingMillis))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
    }

    @Override
    public WebElement getWrappedElement() {
        return getElement();
    }

    @Override
    public WebDriver getWrappedDriver() {
        return getDriver();
    }

    @Override
    public WebDriver getDriver() {
        return driver;
    }

    @Override
    public WebElement getElement() {
        if (element == null && locator != null) {
            element = locator.findElement();
        }
        return element;
    }

    @Override
    public boolean elementWired() {
        try {
            return getElement() != null;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    @Override
    public boolean isVisible() {
        log.debug("Checking element visibility {}", elementLocator());
        try {
            WebElement el = getElement();
            return el != null && el.isDisplayed();
        } catch (ElementNotInteractableException | NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    @Override
    public WrapperWebElement waitUntilVisible() {
        return waitUntilVisible(DEFAULT_TIMEOUT_SECONDS);
    }

    @Override
    public WrapperWebElement waitUntilVisible(long timeOutInSeconds) {
        if (element != null) {
            this.element = waitForCondition(timeOutInSeconds).until(ExpectedConditions.visibilityOf(element));
        } else if (by != null) {
            this.element = waitForCondition(timeOutInSeconds).until(ExpectedConditions.visibilityOfElementLocated(by));
        }
        return this;
    }

    @Override
    public WrapperWebElement waitByUntilVisible() {
        return waitByUntilVisible(DEFAULT_TIMEOUT_SECONDS);
    }

    @Override
    public WrapperWebElement waitByUntilVisible(long timeOutInSeconds) {
        if (by != null) {
            this.element = waitForCondition(timeOutInSeconds).until(ExpectedConditions.visibilityOfElementLocated(by));
        } else {
            waitUntilVisible(timeOutInSeconds);
        }
        return this;
    }

    @Override
    public WrapperWebElement waitUntilPresent() {
        return waitUntilPresent(DEFAULT_TIMEOUT_SECONDS);
    }

    @Override
    public WrapperWebElement waitUntilPresent(long timeOutInSeconds) {
        if (element == null && by != null) {
            this.element = waitForCondition(timeOutInSeconds).until(ExpectedConditions.presenceOfElementLocated(by));
        }
        return this;
    }

    @Override
    public boolean waitUntilNotVisible() {
        return waitUntilNotVisible(DEFAULT_TIMEOUT_SECONDS);
    }

    @Override
    public boolean waitUntilNotVisible(long timeOutInSeconds) {
        if (by != null) {
            return Boolean.TRUE.equals(
                    waitForCondition(timeOutInSeconds).until(ExpectedConditions.invisibilityOfElementLocated(by))
            );
        }
        return element == null || Boolean.TRUE.equals(
                waitForCondition(timeOutInSeconds).until(ExpectedConditions.invisibilityOf(element))
        );
    }

    @Override
    public WrapperWebElement waitUntilEnabled() {
        return waitUntilEnabled(DEFAULT_TIMEOUT_SECONDS);
    }

    @Override
    public WrapperWebElement waitUntilEnabled(long timeOutInSeconds) {
        waitForCondition(timeOutInSeconds).until(d -> {
            try {
                WebElement el = (by != null && element == null) ? d.findElement(by) : getElement();
                if (el != null && el.isEnabled()) {
                    this.element = el;
                    return true;
                }
                return false;
            } catch (NoSuchElementException | StaleElementReferenceException e) {
                return false;
            }
        });
        return this;
    }

    @Override
    public WrapperWebElement waitUntilClickable() {
        return waitUntilClickable(DEFAULT_TIMEOUT_SECONDS);
    }

    @Override
    public WrapperWebElement waitUntilClickable(long timeOutInSeconds) {
        if (element != null) {
            this.element = waitForCondition(timeOutInSeconds).until(ExpectedConditions.elementToBeClickable(element));
        } else if (by != null) {
            this.element = waitForCondition(timeOutInSeconds).until(ExpectedConditions.elementToBeClickable(by));
        }
        return this;
    }

    @Override
    public WrapperWebElement waitUntilDisabled() {
        return waitUntilDisabled(DEFAULT_TIMEOUT_SECONDS);
    }

    @Override
    public WrapperWebElement waitUntilDisabled(long timeOutInSeconds) {
        waitForCondition(timeOutInSeconds).until(d -> {
            try {
                WebElement el = (by != null && element == null) ? d.findElement(by) : getElement();
                if (el != null && !el.isEnabled()) {
                    this.element = el;
                    return true;
                }
                return false;
            } catch (NoSuchElementException | StaleElementReferenceException e) {
                return false;
            }
        });
        return this;
    }

    @Override
    public String getValue() {
        waitUntilPresent();
        String value = getElement().getDomProperty("value");
        log.debug("Element value property is {{}} {}", value, elementLocator());
        return value;
    }

    @Override
    public boolean isPresent() {
        try {
            WebElement el = getElement();
            if (el == null) {
                return false;
            }
            el.isDisplayed();
            return true;
        } catch (ElementNotInteractableException e) {
            return true;
        } catch (NotFoundException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String elementLocator() {
        if (locator != null) {
            return "with { " + locator + " }";
        }
        return by != null ? "with { " + by + " }" : "";
    }
}
