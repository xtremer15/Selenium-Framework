package Utils.factory;

import Utils.WrapperWebElementImpl.WrapperWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.pagefactory.ElementLocator;

import java.lang.reflect.*;
import java.util.Set;

import static Utils.factory.ImplementedByProcessor.getWrapperClass;

public class ElementHandler implements InvocationHandler {
    private static final Set<String> DEFERRED_LOOKUP_METHODS = Set.of(
            "isPresent",
            "isVisible",
            "elementWired",
            "waitUntilVisible",
            "waitByUntilVisible",
            "waitUntilPresent",
            "waitUntilNotVisible",
            "waitUntilEnabled",
            "waitUntilClickable",
            "waitUntilDisabled",
            "waitForCondition",
            "fluentWait",
            "getDriver",
            "getWrappedDriver"
    );

    private final ElementLocator locator;
    private final Class<?> wrappingType;
    private WebDriver driver;

    /**
     * Generates a handler to retrieve the WebElement from a locator for a given WebElement interface descendant.
     *
     * @param interfaceType Interface wrapping this class. It contains a reference the the implementation.
     * @param locator       Element locator that finds the element on a page.
     * @param <T>           type of the interface
     */
    public <T> ElementHandler(Class<T> interfaceType, ElementLocator locator) {
        this.locator = locator;
        if (!WrapperWebElement.class.isAssignableFrom(interfaceType)) {
            throw new RuntimeException("interface not assignable to Element.");
        }

        this.wrappingType = getWrapperClass(interfaceType);
    }

    public <T> ElementHandler(Class<T> interfaceType, ElementLocator locator, WebDriver driver) {
        this.locator = locator;
        this.driver = driver;
        if (!WrapperWebElement.class.isAssignableFrom(interfaceType)) {
            throw new RuntimeException("interface not assignable to Element.");
        }

        this.wrappingType = getWrapperClass(interfaceType);
    }

    @Override
    public Object invoke(Object object, Method method, Object[] objects) throws Throwable {
        switch (method.getName()) {
            case "toString":
                return "Proxy element for: " + locator.toString();
            case "hashCode":
                return System.identityHashCode(object);
            case "equals":
                return object == objects[0];
            case "getWrappedElement":
                return locator.findElement();
            default:
                break;
        }

        By by;
        Field elementField;
        try {
            elementField = locator.getClass().getDeclaredField("by");
            elementField.setAccessible(true);
            by = (By) elementField.get(locator);
        } catch (Exception e) {
            throw new Exception("Failed to obtain element locator - " + locator.toString(), e);
        }

        final WebElement element = DEFERRED_LOOKUP_METHODS.contains(method.getName())
                ? null
                : locator.findElement();

        Constructor<?> cons = wrappingType.getConstructor(WebDriver.class, WebElement.class, By.class, ElementLocator.class);

        try {
            Object thing = cons.newInstance(driver, element, by, locator);
            return method.invoke(wrappingType.cast(thing), objects);
        } catch (InvocationTargetException e) {
            // Unwrap the underlying exception
            throw e.getCause();
        }
    }
}