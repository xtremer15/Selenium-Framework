package Utils.WrapperWebElementImpl;

import Utils.annotation.ImplementedBy;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsElement;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

@ImplementedBy(WrapperWebElementImpl.class)
public interface WrapperWebElement extends WebElement, WrapsElement {

    WebDriver getDriver();

    WebElement getElement();

    FluentWait<WebDriver> fluentWait();

    FluentWait<WebDriver> fluentWait(int timeoutSeconds, int pollingMillis);

    WebDriver getWrappedDriver();

    boolean elementWired();

    boolean isVisible();

    WrapperWebElement waitUntilVisible();

    WrapperWebElement waitUntilVisible(long timeOutInSeconds);

    WrapperWebElement waitByUntilVisible();

    WrapperWebElement waitByUntilVisible(long timeOutInSeconds);

    WrapperWebElement waitUntilPresent();

    WrapperWebElement waitUntilPresent(long timeOutInSeconds);

    boolean waitUntilNotVisible();

    boolean waitUntilNotVisible(long timeOutInSeconds);

    WrapperWebElement waitUntilEnabled();

    WrapperWebElement waitUntilEnabled(long timeOutInSeconds);

    WrapperWebElement waitUntilClickable();

    WrapperWebElement waitUntilClickable(long timeOutInSeconds);

    WrapperWebElement waitUntilDisabled();

    WrapperWebElement waitUntilDisabled(long timeOutInSeconds);

    String getValue();

    @Override
    String getText();

    String getTextContent();

    @Override
    void click();

    void jsClick();

    @Override
    void clear();

    @Override
    void sendKeys(CharSequence... keysToSend);

    void sendKeybyKey(String keysToSend);

    void sendKeybyKey(long timegapMillis, String keysToSend);

    @Override
    void submit();

    @Override
    String getTagName();

    @Override
    String getAttribute(String propertyName);

    @Override
    boolean isSelected();

    @Override
    boolean isEnabled();

    List<WrapperWebElement> findAllBy(By by);

    WrapperWebElement findBy(By by);

    @Override
    boolean isDisplayed();

    @Override
    Point getLocation();

    @Override
    Dimension getSize();

    @Override
    Rectangle getRect();

    @Override
    String getCssValue(String propertyName);

    void highlight();

    void scrollIntoView();

    void refresh();

    @Override
    <X> X getScreenshotAs(OutputType<X> target);

    WebDriverWait waitForCondition();

    WebDriverWait waitForCondition(long timeOutInSeconds);

    boolean isPresent();
}
