package Utils.factory;

import org.openqa.selenium.SearchContext;
import org.openqa.selenium.support.pagefactory.ElementLocator;
import org.openqa.selenium.support.pagefactory.ElementLocatorFactory;

import java.lang.reflect.Field;
import java.util.Objects;

public class LocatorFactory implements ElementLocatorFactory {

    private final SearchContext searchContext;

    public LocatorFactory(final SearchContext searchContext) {
        this.searchContext = Objects.requireNonNull(searchContext, "SearchContext / WebDriver instance must not be null");
    }

    @Override
    public ElementLocator createLocator(final Field field) {
        return new CustomElementLocator(searchContext, field);
    }
}
