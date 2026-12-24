package Utils.WrapperWebElementImpl;

import Utils.Sleeper;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Coordinates;
import org.openqa.selenium.interactions.Locatable;
import org.openqa.selenium.support.pagefactory.ElementLocator;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class WrapperWebElementImpl implements WrapperWebElement {

    protected WebElement element;
    protected By by;
    protected WebDriver driver;
    protected ElementLocator locator;


    /**
     * Creates a Element for a given WebElement.
     *
     * @param driver  WebDriver
     * @param element WebElement to wrap up
     * @param by      by locator to wrap WebElement
     * @param locator element locator
     */
    public WrapperWebElementImpl(final WebDriver driver, final WebElement element, final By by, final ElementLocator locator) {
        this.driver = driver;
        this.element = element;
        this.by = by;
        this.locator = locator;
    }

    /**
     * @see WebElement#click()
     */
    @Override
    public void click() {
        waitUntilEnabled();
        getElement().click();
    }

    @Override
    public void jsClick() {
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].scrollIntoView(true);arguments[0].click();", getElement());
    }

    /**
     * @see WebElement#submit()
     */
    @Override
    public void submit() {
        waitUntilPresent();
        getElement().submit();
    }

    /**
     * @see WebElement#sendKeys(CharSequence...)
     */
    @Override
    public void sendKeys(CharSequence... textToSet) {
        waitUntilPresent();
        getElement().sendKeys(textToSet);
        String keys = "";
        for (CharSequence key : textToSet) {
            if (key instanceof Keys) {
                if (keys.isEmpty()) {
                    keys = "Key." + ((Keys) key).name();
                } else {
                    keys += " + Key." + ((Keys) key).name();
                }
            } else {
                if (keys.isEmpty()) {
                    keys = key.toString();
                } else {
                    keys += key.toString();
                }
            }
        }
        log("Sending text/keys { " + keys + " } to the textbox " + elementLocator());
    }

    /**
     * @param textToSet text to set
     * @see WrapperWebElement#sendKeybyKey(String)
     */
    @Override
    public void sendKeybyKey(String textToSet) {
        waitUntilPresent();
        Arrays.stream(textToSet.split("")).forEach(str -> {
            getElement().sendKeys(str);
            Sleeper.sleep(200);
        });
    }

    /**
     * @param timegap   time gap between each key stroke in millis
     * @param textToSet test to set
     * @see WrapperWebElement#sendKeybyKey(long, String)
     */
    @Override
    public void sendKeybyKey(long timegap, String textToSet) {
        waitUntilPresent();
        Arrays.stream(textToSet.split("")).forEach(str -> {
            getElement().sendKeys(str);
            Sleeper.sleep(timegap);
        });
    }

    /**
     * @see WebElement#clear()
     */
    @Override
    public void clear() {
        waitUntilPresent();
        getElement().clear();
    }

    /**
     * @see WebElement#getTagName()
     */
    @Override
    public String getTagName() {
        waitUntilPresent();
        String tagName = getElement().getTagName();
        return tagName;
    }

    /**
     * @see WebElement#getAttribute(String)
     */
    @Override
    public String getAttribute(String attr) {
        waitUntilPresent();
        String value = getElement().getAttribute(attr);
        return value;
    }

    /**
     * @see WebElement#isSelected()
     */
    @Override
    public boolean isSelected() {
        waitUntilPresent();
        boolean selected = getElement().isSelected();
        return selected;
    }

    /**
     * @see WebElement#isEnabled()
     */
    @Override
    public boolean isEnabled() {
        waitUntilPresent();
        boolean enabled = getElement().isEnabled();
        return enabled;
    }

    /**
     * @see WebElement#getText()
     */
    @Override
    public String getText() {
        waitUntilPresent();
        String text = getElement().getText();
        if (text.equals("")) {
            Sleeper.sleep(500);
            text = getElement().getText();
        }
        return text;
    }

    /**
     * @see WebElement#findElements(By)
     */
    @Override
    public List<WebElement> findElements(By by) {
        log("Finding the element list with DefaultElementLocator { " + by.toString() + " }");
        return getElement().findElements(by);
    }

    /**
     * @see WebElement#findElement(By)
     */
    @Override
    public WebElement findElement(By by) {
        log("Finding the element with DefaultElementLocator { " + by.toString() + " }");
        return getElement().findElement(by);
    }

    @Override
    public String getTextContent() {
        waitUntilPresent();
        String text = getElement().getAttribute("textContent");
        log("Element text content is { " + text + " } " + elementLocator());
        return text;
    }

    @Override
    public List<WrapperWebElement> findAllBy(By by) {
        waitUntilPresent();
        return findElements(by).stream().map(element -> new WrapperWebElementImpl(driver, element, by, null)).collect(Collectors.toList());
    }

    @Override
    public WrapperWebElement findBy(By by) {
        waitUntilPresent();
        return new WrapperWebElementImpl(driver, findElement(by), by, null);
    }

    /**
     * @see WebElement#isDisplayed()
     */
    @Override
    public boolean isDisplayed() {
        waitUntilPresent();
        boolean isdisplayed = getElement().isDisplayed();
        log("Element is displayed { " + isdisplayed + " } " + elementLocator());
        return isdisplayed;
    }

    /**
     * @see WebElement#getLocation()
     */
    @Override
    public Point getLocation() {
        waitUntilPresent();
        Point point = getElement().getLocation();
        log("Element point X,Y { " + point.toString() + " } " + elementLocator());
        return point;
    }

    /**
     * @see WebElement#getSize()
     */
    @Override
    public Dimension getSize() {
        waitUntilPresent();
        Dimension dimension = getElement().getSize();
        log("Element width,height { " + dimension.toString() + " } " + elementLocator());
        return dimension;
    }

    /**
     * @see WebElement#getRect()
     */
    @Override
    public Rectangle getRect() {
        waitUntilPresent();
        Rectangle rect = getElement().getRect();
        log("Element x,y { " + rect.getPoint().toString() + " } and width,height { " + rect.getDimension().toString() + " } " + elementLocator());
        return rect;
    }

    /**
     * @see WebElement#getCssValue(String)
     */
    @Override
    public String getCssValue(String css) {
        waitUntilPresent();
        String cssValue = getElement().getCssValue(css);
        log("Element CSS value is  { " + cssValue + " } " + elementLocator());
        return cssValue;
    }

    @Override
    public void highlight() {
    }

    @Override
    public void scrollIntoView() {
        waitUntilPresent();
        log("Scrolling Element into view " + elementLocator());
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].scrollIntoView(true);", getElement());
    }

    @Override
    public void refresh() {
        ((JavascriptExecutor) getDriver()).executeScript("const tracker = arguments[0]._valueTracker;\n" +
                "            if (tracker) {\n" +
                "                tracker.setValue('');\n" +
                "            }\n" +
                "            arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", getElement());
    }

    /**
     * @see WebElement#getScreenshotAs(OutputType)
     */
    @Override
    public <X> X getScreenshotAs(OutputType<X> outputType) throws WebDriverException {
        log("Take Screenshot");
        return getElement().getScreenshotAs(outputType);
    }

    @Override
    public WebDriverWait waitForCondition() {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(10));
    }

    @Override
    public FluentWait fluentWait() {
        return new FluentWait<>(getDriver())
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(500))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
    }

    @Override
    public FluentWait fluentWait(int timeout, int pollingtime) {
        return new FluentWait<>(getDriver())
                .withTimeout(Duration.ofSeconds(timeout))
                .pollingEvery(Duration.ofSeconds(pollingtime))
                .ignoring(NoSuchElementException.class);
    }

    public WebDriverWait waitForCondition(long timeOutInSeconds) {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(timeOutInSeconds));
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
    public Coordinates getCoordinates() {
        log("Locating Element Coordinates " + elementLocator());
        return ((Locatable) getElement()).getCoordinates();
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
        log("Element visibility");
        try {
            WebElement element = getElement();
            return (element != null) && (element.isDisplayed());
        } catch (ElementNotInteractableException | NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    @Override
    public WrapperWebElement waitUntilVisible() {
        return waitUntilVisible(10);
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
        return waitByUntilVisible(10);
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
        return waitUntilPresent(10);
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
        return waitUntilNotVisible(10);
    }

    @Override
    public boolean waitUntilNotVisible(long timeOutInSeconds) {
        if (element != null) {
            return Boolean.TRUE.equals(
                    waitForCondition(timeOutInSeconds).until(ExpectedConditions.invisibilityOf(element))
            );
        }
        return by == null || Boolean.TRUE.equals(
                waitForCondition(timeOutInSeconds).until(ExpectedConditions.invisibilityOfElementLocated(by))
        );
    }

    @Override
    public WrapperWebElement waitUntilEnabled() {
        return waitUntilEnabled(10);
    }

    @Override
    public WrapperWebElement waitUntilEnabled(long timeOutInSeconds) {
        waitForCondition(timeOutInSeconds).until(d -> {
            try {
                WebElement el = (locator != null) ? locator.findElement() : element;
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
        return waitUntilClickable(10);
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
        return waitUntilDisabled(10);
    }

    @Override
    public WrapperWebElement waitUntilDisabled(long timeOutInSeconds) {
        waitForCondition(timeOutInSeconds).until(d -> {
            try {
                WebElement el = (locator != null) ? locator.findElement() : element;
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
        String value = getElement().getAttribute("value");
        log("Element value attribute is { " + value + " } " + elementLocator());
        return value;
    }

    @Override
    public boolean isPresent() {
        try {
            WebElement element = getElement();
            if (element == null) {
                return false;
            }
            element.isDisplayed();
            return true;
        } catch (ElementNotInteractableException e) {
            return true;
        } catch (NotFoundException | StaleElementReferenceException e) {
            return false;
        }
    }

    /**
     * Method to log the locator
     *
     * @return locator
     */
    private String elementLocator() {
        if (locator != null) {
            return "with { " + locator.toString() + " }";
        }
        return by != null ? "with { " + by.toString() + " }" : "";
    }

    private void log(String message) {
//        if (LOG) {
//            Logger.info(message);
//        }
    }
}