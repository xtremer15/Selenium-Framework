package Annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Verifies that one or more Selenium elements are visible on the page before an action runs.
 *
 * <p>Supported targets (all work with single elements and multiple elements / {@code List<WebElement>}):
 * <ul>
 *   <li><b>{@link ElementType#FIELD}:</b> Marks one or more {@code @FindBy} / {@code By} fields on a Page Object.
 *       Checked automatically when invoked directly through {@code ElementHandler} or in bulk by
 *       {@link ElementVisibilityAspect} when a method or class is annotated.</li>
 *   <li><b>{@link ElementType#METHOD}:</b> Intercepted by Spring AOP ({@link ElementVisibilityAspect}).
 *       Specify {@link #elements()} to check specific fields by name (e.g. {@code elements = {"searchInput", "contactBtn"}}),
 *       or leave {@link #elements()} empty to validate all {@code @CheckElementVisibility}-annotated fields on the page.</li>
 *   <li><b>{@link ElementType#PARAMETER}:</b> Validates every annotated {@code WebElement}, {@code List<WebElement>},
 *       or {@code By} parameter passed to a Spring bean method.</li>
 *   <li><b>{@link ElementType#TYPE}:</b> Validates all {@code @CheckElementVisibility}-annotated fields on the Page Object
 *       before any public method on that page executes.</li>
 * </ul>
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.TYPE})
public @interface CheckElementVisibility {

    /**
     * Optional field names on the target Page Object to validate when placed on a method or class.
     * Supports multiple fields (single elements, {@code List<WebElement>}, or {@code By} locators).
     * When empty, all fields annotated with {@code @CheckElementVisibility} on the target object are checked.
     */
    String[] elements() default {};

    /**
     * Explicit wait timeout in seconds before failing. Use {@code 0} for an immediate visibility check.
     */
    long timeoutSeconds() default 5L;

    /**
     * Applies when checking a {@code List<? extends WebElement>} or {@code By} matching multiple nodes:
     * {@code true} requires every matched element to be visible (and list non-empty);
     * {@code false} passes as soon as at least one matched element is visible.
     */
    boolean waitAll() default true;
}
