package Utils.factory;

import Annotations.CheckElementVisibility;
import Utils.WrapperWebElementImpl.WrapperWebElement;
import Utils.WrapperWebElementImpl.WrapperWebElementImpl;
import Utils.annotation.ImplementedBy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsElement;
import org.openqa.selenium.support.FindAll;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.FindBys;
import org.openqa.selenium.support.pagefactory.ElementLocator;
import org.openqa.selenium.support.pagefactory.ElementLocatorFactory;
import org.openqa.selenium.support.pagefactory.FieldDecorator;
import org.openqa.selenium.support.pagefactory.internal.LocatingElementListHandler;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.util.List;

public class ElementDecorator implements FieldDecorator {

    private final ElementLocatorFactory factory;
    protected final WebDriver driver;

    public ElementDecorator(ElementLocatorFactory factory, WebDriver driver) {
        this.factory = factory;
        this.driver = driver;
    }

    @Override
    public Object decorate(ClassLoader loader, Field field) {
        if (!(WebElement.class.isAssignableFrom(field.getType()) || isDecoratableList(field))) {
            return null;
        }

        if (field.getDeclaringClass() == WrapperWebElementImpl.class) {
            return null;
        }

        ElementLocator locator = factory.createLocator(field);
        if (locator == null) {
            return null;
        }

        Class<?> fieldType = field.getType();
        if (WebElement.class.equals(fieldType)) {
            fieldType = WrapperWebElement.class;
        }

        CheckElementVisibility visibilityCheck = field.getAnnotation(CheckElementVisibility.class);

        if (WebElement.class.isAssignableFrom(fieldType)) {
            return proxyForLocator(loader, fieldType, locator, driver, visibilityCheck, field.getName());
        } else if (List.class.isAssignableFrom(fieldType)) {
            Class<?> erasureClass = getErasureClass(field);
            return proxyForListLocator(loader, erasureClass, locator, driver);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    protected <T> List<T> proxyForListLocator(ClassLoader loader, Class<T> interfaceType, ElementLocator locator, WebDriver driver) {
        InvocationHandler handler;
        if (interfaceType != null && interfaceType.isAnnotationPresent(ImplementedBy.class)) {
            handler = new ElementListHandler(interfaceType, locator, driver);
        } else {
            handler = new LocatingElementListHandler(locator);
        }
        return (List<T>) Proxy.newProxyInstance(loader, new Class<?>[]{List.class}, handler);
    }

    protected <T> T proxyForLocator(ClassLoader loader, Class<T> fieldType, ElementLocator locator, WebDriver driver) {
        return proxyForLocator(loader, fieldType, locator, driver, null, null);
    }

    protected <T> T proxyForLocator(ClassLoader loader,
                                    Class<T> fieldType,
                                    ElementLocator locator,
                                    WebDriver driver,
                                    CheckElementVisibility visibilityCheck,
                                    String fieldName) {
        InvocationHandler handler = new ElementHandler(fieldType, locator, driver, visibilityCheck, fieldName);
        return fieldType.cast(Proxy.newProxyInstance(
                loader,
                new Class<?>[]{fieldType, WebElement.class, WrapsElement.class},
                handler
        ));
    }

    private Class<?> getErasureClass(Field field) {
        Type genericType = field.getGenericType();
        if (!(genericType instanceof ParameterizedType parameterizedType)) {
            return null;
        }
        Type actualType = parameterizedType.getActualTypeArguments()[0];
        return actualType instanceof Class<?> clazz ? clazz : null;
    }

    private boolean isDecoratableList(Field field) {
        if (!List.class.isAssignableFrom(field.getType())) {
            return false;
        }

        Class<?> erasureClass = getErasureClass(field);
        if (erasureClass == null || !WebElement.class.isAssignableFrom(erasureClass)) {
            return false;
        }

        return field.isAnnotationPresent(FindBy.class)
                || field.isAnnotationPresent(FindBys.class)
                || field.isAnnotationPresent(FindAll.class);
    }
}
