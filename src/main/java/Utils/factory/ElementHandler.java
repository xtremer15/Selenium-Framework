package Utils.factory;

import Utils.WrapperWebElementImpl.WrapperWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.pagefactory.ElementLocator;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Set;

import static Utils.factory.ImplementedByProcessor.getWrapperClass;

public class ElementHandler implements InvocationHandler {

    /**
     * Methods that check presence/visibility or wait for an element and therefore
     * must not fail eagerly if the element is not yet in the DOM.
     */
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
    private final WebDriver driver;

    public <T> ElementHandler(Class<T> interfaceType, ElementLocator locator, WebDriver driver) {
        this.locator = locator;
        this.driver = driver;
        if (!WrapperWebElement.class.isAssignableFrom(interfaceType)) {
            throw new IllegalArgumentException("Interface " + interfaceType.getName() + " is not assignable to WrapperWebElement.");
        }
        this.wrappingType = getWrapperClass(interfaceType);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if ("toString".equals(method.getName())) {
            return "Proxy element for: " + locator;
        }

        By by = (locator instanceof CustomElementLocator customLocator) ? customLocator.getBy() : null;

        if ("getWrappedElement".equals(method.getName())) {
            return locator.findElement();
        }

        WebElement element = null;
        if (!DEFERRED_LOOKUP_METHODS.contains(method.getName())) {
            try {
                element = locator.findElement();
            } catch (NoSuchElementException e) {
                throw e;
            }
        }

        Constructor<?> cons = wrappingType.getConstructor(WebDriver.class, WebElement.class, By.class, ElementLocator.class);
        try {
            Object instance = cons.newInstance(driver, element, by, locator);
            return method.invoke(wrappingType.cast(instance), args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
