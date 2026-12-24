package Annotations;

import java.util.Collections;
import java.util.List;

/**
 * Thrown when one or more elements validated by {@link CheckElementVisibility} are not visible on the page.
 */
public class ElementVisibilityException extends RuntimeException {

    private final List<String> failedElements;

    public ElementVisibilityException(String message, List<String> failedElements) {
        super(message);
        this.failedElements = Collections.unmodifiableList(failedElements);
    }

    public List<String> getFailedElements() {
        return failedElements;
    }
}
