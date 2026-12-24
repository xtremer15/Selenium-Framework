package Annotations;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Core visibility verification engine shared by {@link ElementVisibilityAspect} (Spring AOP)
 * and {@link Utils.factory.ElementHandler} (field proxy checks).
 */
@Slf4j
public final class ElementVisibilityValidator {

    private ElementVisibilityValidator() {
    }

    /**
     * Validates a single target value ({@link WebElement}, {@code Collection<? extends WebElement>}, or {@link By}).
     *
     * @param driver         optional {@link WebDriver} used for explicit waits and {@link By} lookups
     * @param label          human-readable element/field label for diagnostics
     * @param target         element, collection of elements, or {@link By} locator
     * @param timeoutSeconds explicit wait timeout in seconds ({@code 0} = immediate check)
     * @param waitAll        for collections / multi-element locators, require all elements visible ({@code true}) or any ({@code false})
     * @return {@code true} if the visibility condition is satisfied
     */
    public static boolean isVisible(WebDriver driver, String label, Object target, long timeoutSeconds, boolean waitAll) {
        if (target == null) {
            log.warn("Visibility check failed for '{}': value is null", label);
            return false;
        }

        if (timeoutSeconds > 0 && driver != null) {
            try {
                return Boolean.TRUE.equals(new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                        .ignoring(NoSuchElementException.class)
                        .ignoring(StaleElementReferenceException.class)
                        .ignoring(ElementNotInteractableException.class)
                        .until(d -> checkNow(d, target, waitAll)));
            } catch (TimeoutException e) {
                log.debug("Timed out after {}s waiting for '{}' to be visible", timeoutSeconds, label);
                return false;
            }
        }

        return checkNow(driver, target, waitAll);
    }

    /**
     * Validates multiple named targets and throws a single aggregated {@link ElementVisibilityException}
     * listing every element that failed visibility.
     */
    public static void assertAllVisible(WebDriver driver, List<ElementCheck> checks) {
        List<String> failures = new ArrayList<>();
        for (ElementCheck check : checks) {
            boolean ok = isVisible(driver, check.label(), check.target(), check.timeoutSeconds(), check.waitAll());
            if (ok) {
                log.info("[VisibilityCheck] '{}' -> VISIBLE", check.label());
            } else {
                log.warn("[VisibilityCheck] '{}' -> NOT VISIBLE (timeout={}s)", check.label(), check.timeoutSeconds());
                failures.add(check.label() + " (timeout=" + check.timeoutSeconds() + "s)");
            }
        }
        if (!failures.isEmpty()) {
            throw new ElementVisibilityException(
                    "Elements not visible on page: " + String.join(", ", failures),
                    failures
            );
        }
    }

    private static boolean checkNow(WebDriver driver, Object target, boolean waitAll) {
        try {
            if (target instanceof WebElement element) {
                return element.isDisplayed();
            }
            if (target instanceof By by) {
                if (driver == null) {
                    return false;
                }
                List<WebElement> found = driver.findElements(by);
                return checkCollection(found, waitAll);
            }
            if (target instanceof Collection<?> collection) {
                return checkCollection(collection, waitAll);
            }
            return false;
        } catch (NoSuchElementException | StaleElementReferenceException | ElementNotInteractableException e) {
            return false;
        }
    }

    private static boolean checkCollection(Collection<?> elements, boolean waitAll) {
        if (elements.isEmpty()) {
            return false;
        }
        int checked = 0;
        for (Object item : elements) {
            if (!(item instanceof WebElement el)) {
                continue;
            }
            checked++;
            boolean displayed = el.isDisplayed();
            if (waitAll && !displayed) {
                return false;
            }
            if (!waitAll && displayed) {
                return true;
            }
        }
        return checked > 0 && waitAll;
    }

    public record ElementCheck(String label, Object target, long timeoutSeconds, boolean waitAll) {
    }
}
