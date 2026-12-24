package Utils.factory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.FieldDecorator;

import java.lang.reflect.Constructor;

/**
 * Custom {@link PageFactory} entry point that wires Page Object fields using {@link ElementDecorator}
 * and {@link LocatorFactory} so typed {@link Utils.WrapperWebElementImpl.WrapperWebElement} proxies
 * (annotated with {@link Utils.annotation.ImplementedBy}) are initialized lazily.
 */
public final class ExtendedPageFactory {

    private ExtendedPageFactory() {
    }

    /**
     * Instantiates the given Page Object class and initializes its annotated element fields
     * using {@link ElementDecorator} and {@link LocatorFactory}.
     *
     * @param driver           the {@link WebDriver} used to locate and interact with elements
     * @param pageClassToProxy the Page Object class to instantiate and initialize
     * @param <T>              the Page Object type
     * @return the initialized Page Object instance
     * @see org.openqa.selenium.support.PageFactory#initElements(org.openqa.selenium.WebDriver, Class)
     */
    public static <T> T initElements(WebDriver driver, Class<T> pageClassToProxy) {
        T page = instantiatePage(driver, pageClassToProxy);
        initElements(driver, page);
        return page;
    }

    /**
     * Initializes annotated element fields on an already instantiated Page Object
     * using {@link ElementDecorator} and {@link LocatorFactory}.
     *
     * @param driver the {@link WebDriver} used to locate and interact with elements
     * @param page   the Page Object instance whose fields should be proxied
     * @see org.openqa.selenium.support.PageFactory#initElements(org.openqa.selenium.support.pagefactory.FieldDecorator, Object)
     */
    public static void initElements(WebDriver driver, Object page) {
        PageFactory.initElements(new ElementDecorator(new LocatorFactory(driver), driver), page);
    }

    /**
     * Initializes annotated element fields on a Page Object using a custom {@link LocatorFactory}
     * wrapped by {@link ElementDecorator}.
     *
     * @param factory the {@link LocatorFactory} used to create element locators
     * @param driver  the {@link WebDriver} passed to element proxies
     * @param page    the Page Object instance whose fields should be proxied
     * @see org.openqa.selenium.support.PageFactory#initElements(org.openqa.selenium.support.pagefactory.ElementLocatorFactory, Object)
     */
    public static void initElements(LocatorFactory factory, WebDriver driver, Object page) {
        PageFactory.initElements(new ElementDecorator(factory, driver), page);
    }

    /**
     * Initializes annotated element fields on a Page Object using a custom {@link FieldDecorator}.
     *
     * @param decorator the {@link FieldDecorator} used to decorate Page Object fields
     * @param page      the Page Object instance whose fields should be proxied
     * @see org.openqa.selenium.support.PageFactory#initElements(org.openqa.selenium.support.pagefactory.FieldDecorator, Object)
     */
    public static void initElements(FieldDecorator decorator, Object page) {
        PageFactory.initElements(decorator, page);
    }

    /**
     * Instantiates the given Page Object class, preferring a constructor that accepts a
     * {@link WebDriver} and falling back to a no-arg constructor if none is found.
     *
     * @param driver           the {@link WebDriver} to pass if a matching constructor exists
     * @param pageClassToProxy the Page Object class to instantiate
     * @param <T>              the Page Object type
     * @return a new instance of {@code pageClassToProxy}
     */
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
