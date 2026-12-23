package Utils.factory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.FieldDecorator;

import java.lang.reflect.Constructor;

public final class ExtendedPageFactory {

    private ExtendedPageFactory() {
    }

    public static <T> T initElements(WebDriver driver, Class<T> pageClassToProxy) {
        T page = instantiatePage(driver, pageClassToProxy);
        initElements(driver, page);
        return page;
    }

    public static void initElements(WebDriver driver, Object page) {
        PageFactory.initElements(new ElementDecorator(new LocatorFactory(driver), driver), page);
    }

    public static void initElements(LocatorFactory factory, WebDriver driver, Object page) {
        PageFactory.initElements(new ElementDecorator(factory, driver), page);
    }

    public static void initElements(FieldDecorator decorator, Object page) {
        PageFactory.initElements(decorator, page);
    }

    private static <T> T instantiatePage(WebDriver driver, Class<T> pageClassToProxy) {
        try {
            try {
                Constructor<T> constructor = pageClassToProxy.getDeclaredConstructor(WebDriver.class);
                constructor.setAccessible(true);
                return constructor.newInstance(driver);
            } catch (NoSuchMethodException e) {
                Constructor<T> defaultConstructor = pageClassToProxy.getDeclaredConstructor();
                defaultConstructor.setAccessible(true);
                return defaultConstructor.newInstance();
            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to instantiate page class: " + pageClassToProxy.getName(), e);
        }
    }
}
