package Utils.factory;

import Annotations.CheckElementVisibility;
import Annotations.ElementVisibilityException;
import Annotations.ElementVisibilityValidator;
import Utils.WrapperWebElementImpl.WrapperWebElement;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.pagefactory.ElementLocator;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Set;

import static Utils.factory.ImplementedByProcessor.getWrapperClass;

@Slf4j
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
    private final WebDriver driver;
    private final CheckElementVisibility visibilityCheck;
    private final String fieldName;

    public <T> ElementHandler(Class<T> interfaceType, ElementLocator locator, WebDriver driver) {
        this(interfaceType, locator, driver, null, null);
    }

    public <T> ElementHandler(Class<T> interfaceType,
                              ElementLocator locator,
                              WebDriver driver,
                              CheckElementVisibility visibilityCheck,
                              String fieldName) {
        this.locator = locator;
        this.driver = driver;
        this.visibilityCheck = visibilityCheck;
        this.fieldName = fieldName;
        if (!WrapperWebElement.class.isAssignableFrom(interfaceType)) {
            throw new IllegalArgumentException("Interface " + interfaceType.getName() + " is not assignable to WrapperWebElement.");
        }
        this.wrappingType = getWrapperClass(interfaceType);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        switch (method.getName()) {
            case "toString":
                return "Proxy element for: " + locator;
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
            case "getWrappedElement":
                return locator.findElement();
            default:
                break;
        }

        By by = (locator instanceof CustomElementLocator customLocator) ? customLocator.getBy() : null;
        boolean deferred = DEFERRED_LOOKUP_METHODS.contains(method.getName());
        WebElement element = deferred ? null : locator.findElement();

        if (!deferred && visibilityCheck != null && !"isDisplayed".equals(method.getName())) {
            String label = (fieldName != null) ? fieldName : locator.toString();
            log.info("[Field @CheckElementVisibility] Checking '{}' before {}()", label, method.getName());
            boolean visible = ElementVisibilityValidator.isVisible(
                    driver, label, element, visibilityCheck.timeoutSeconds(), visibilityCheck.waitAll()
            );
            if (!visible) {
                log.warn("[Field @CheckElementVisibility] '{}' -> NOT VISIBLE (timeout={}s)", label, visibilityCheck.timeoutSeconds());
                throw new ElementVisibilityException(
                        "Element '" + label + "' is not visible on page (timeout=" + visibilityCheck.timeoutSeconds() + "s)",
                        java.util.List.of(label)
                );
            }
            log.info("[Field @CheckElementVisibility] '{}' -> VISIBLE", label);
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
