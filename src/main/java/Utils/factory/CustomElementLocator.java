package Utils.factory;

import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.support.pagefactory.Annotations;
import org.openqa.selenium.support.pagefactory.DefaultElementLocator;

import java.lang.reflect.Field;

/**
 * Extension of {@link DefaultElementLocator} that exposes the resolved {@link By} locator
 * directly without reflecting into Selenium's private fields.
 */
public class CustomElementLocator extends DefaultElementLocator {

    private final By by;

    public CustomElementLocator(SearchContext searchContext, Field field) {
        super(searchContext, field);
        this.by = new Annotations(field).buildBy();
    }

    public By getBy() {
        return by;
    }
}

