package Utils.Interfaces.Implementation;

import Utils.Interfaces.Input;
import Utils.WrapperWebElementImpl.WrapperWebElementImpl;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.pagefactory.ElementLocator;

public class InputImpl extends WrapperWebElementImpl implements Input {

    private static final long DEFAULT_KEYSTROKE_DELAY_MILLIS = 168L;

    public InputImpl(WebDriver driver, WebElement element, By by, ElementLocator locator) {
        super(driver, element, by, locator);
    }

    @Override
    public void simulateUserTyping(String textToType) {
        sendKeybyKey(DEFAULT_KEYSTROKE_DELAY_MILLIS, textToType);
    }
}
