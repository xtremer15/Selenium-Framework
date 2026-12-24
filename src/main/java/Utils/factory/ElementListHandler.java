package Utils.factory;

import Utils.WrapperWebElementImpl.WrapperWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.pagefactory.ElementLocator;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class ElementListHandler implements InvocationHandler {

    private final ElementLocator locator;
    private final Class<?> wrappingType;
    private final WebDriver driver;

    public <T> ElementListHandler(Class<T> interfaceType, ElementLocator locator, WebDriver driver) {
        this.locator = locator;
        this.driver = driver;
        if (!WrapperWebElement.class.isAssignableFrom(interfaceType)) {
            throw new IllegalArgumentException("Interface " + interfaceType.getName() + " is not assignable to WrapperWebElement.");
        }
        this.wrappingType = ImplementedByProcessor.getWrapperClass(interfaceType);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        By by = (locator instanceof CustomElementLocator customLocator) ? customLocator.getBy() : null;

        List<WebElement> foundElements = locator.findElements();
        List<Object> wrappedList = new ArrayList<>(foundElements.size());
        Constructor<?> cons = wrappingType.getConstructor(WebDriver.class, WebElement.class, By.class, ElementLocator.class);

        for (WebElement element : foundElements) {
            Object instance = cons.newInstance(driver, element, by, locator);
            wrappedList.add(wrappingType.cast(instance));
        }

        try {
            return method.invoke(wrappedList, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
