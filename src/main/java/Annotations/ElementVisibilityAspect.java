package Annotations;

import ContextConfig.UI.BasePage;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WrapsDriver;
import org.springframework.beans.factory.ObjectProvider;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Spring AOP aspect enforcing {@link CheckElementVisibility} across single or multiple elements on:
 * <ul>
 *   <li>Methods annotated with {@code @CheckElementVisibility} (explicit {@code elements = {...}} or all annotated fields)</li>
 *   <li>Classes annotated with {@code @CheckElementVisibility} (all annotated fields before any public method)</li>
 *   <li>Method parameters annotated with {@code @CheckElementVisibility} (one or many parameters)</li>
 * </ul>
 */
@Slf4j
@Aspect
public class ElementVisibilityAspect {

    private final ObjectProvider<WebDriver> webDriverProvider;

    public ElementVisibilityAspect(ObjectProvider<WebDriver> webDriverProvider) {
        this.webDriverProvider = webDriverProvider;
    }

    /**
     * Intercepts any method annotated directly with {@link CheckElementVisibility}.
     */
    @Before("@annotation(check)")
    public void verifyMethodElements(JoinPoint joinPoint, CheckElementVisibility check) {
        Object target = joinPoint.getTarget();
        WebDriver driver = resolveDriver(target);
        List<ElementVisibilityValidator.ElementCheck> checks = new ArrayList<>();

        if (check.elements().length > 0) {
            for (String fieldName : check.elements()) {
                Field field = findField(target.getClass(), fieldName);
                if (field == null) {
                    throw new ElementVisibilityException(
                            "Field '" + fieldName + "' declared in @CheckElementVisibility was not found on " + target.getClass().getSimpleName(),
                            List.of(fieldName)
                    );
                }
                checks.add(new ElementVisibilityValidator.ElementCheck(
                        target.getClass().getSimpleName() + "." + fieldName,
                        readField(field, target),
                        check.timeoutSeconds(),
                        check.waitAll()
                ));
            }
        } else {
            // No explicit names -> collect ALL @CheckElementVisibility-annotated fields on the page
            collectAnnotatedFields(target, check, checks);
        }

        // Also include any @CheckElementVisibility-annotated method parameters
        collectAnnotatedParameters(joinPoint, checks);

        if (!checks.isEmpty()) {
            log.info("[AOP @CheckElementVisibility] Method {} -> validating {} element(s): {}",
                    joinPoint.getSignature().toShortString(), checks.size(),
                    checks.stream().map(ElementVisibilityValidator.ElementCheck::label).toList());
            ElementVisibilityValidator.assertAllVisible(driver, checks);
            log.info("[AOP @CheckElementVisibility] Method {} -> all {} element(s) visible",
                    joinPoint.getSignature().toShortString(), checks.size());
        }
    }

    /**
     * Intercepts public methods on classes annotated with {@link CheckElementVisibility}
     * (unless already handled by a method-level {@link CheckElementVisibility}).
     */
    @Before("@within(check) && execution(public * *(..)) && !@annotation(Annotations.CheckElementVisibility)")
    public void verifyClassElements(JoinPoint joinPoint, CheckElementVisibility check) {
        Object target = joinPoint.getTarget();
        WebDriver driver = resolveDriver(target);
        List<ElementVisibilityValidator.ElementCheck> checks = new ArrayList<>();

        if (check.elements().length > 0) {
            for (String fieldName : check.elements()) {
                Field field = findField(target.getClass(), fieldName);
                if (field != null) {
                    checks.add(new ElementVisibilityValidator.ElementCheck(
                            target.getClass().getSimpleName() + "." + fieldName,
                            readField(field, target),
                            check.timeoutSeconds(),
                            check.waitAll()
                    ));
                }
            }
        } else {
            collectAnnotatedFields(target, check, checks);
        }

        if (!checks.isEmpty()) {
            log.info("[AOP @CheckElementVisibility] Class {} -> validating {} element(s): {}",
                    joinPoint.getSignature().toShortString(), checks.size(),
                    checks.stream().map(ElementVisibilityValidator.ElementCheck::label).toList());
            ElementVisibilityValidator.assertAllVisible(driver, checks);
            log.info("[AOP @CheckElementVisibility] Class {} -> all {} element(s) visible",
                    joinPoint.getSignature().toShortString(), checks.size());
        }
    }

    /**
     * Intercepts public methods that have one or more {@link CheckElementVisibility}-annotated parameters
     * (when the method itself is not already annotated with {@link CheckElementVisibility}).
     */
    @Before("execution(public * *(.., @Annotations.CheckElementVisibility (*), ..)) && !@annotation(Annotations.CheckElementVisibility)")
    public void verifyAnnotatedParameters(JoinPoint joinPoint) {
        List<ElementVisibilityValidator.ElementCheck> checks = new ArrayList<>();
        collectAnnotatedParameters(joinPoint, checks);

        if (!checks.isEmpty()) {
            WebDriver driver = resolveDriver(joinPoint.getTarget());
            log.info("[AOP @CheckElementVisibility] Parameters {} -> validating {} element(s): {}",
                    joinPoint.getSignature().toShortString(), checks.size(),
                    checks.stream().map(ElementVisibilityValidator.ElementCheck::label).toList());
            ElementVisibilityValidator.assertAllVisible(driver, checks);
            log.info("[AOP @CheckElementVisibility] Parameters {} -> all {} element(s) visible",
                    joinPoint.getSignature().toShortString(), checks.size());
        }
    }

    private void collectAnnotatedFields(Object target,
                                        CheckElementVisibility parentConfig,
                                        List<ElementVisibilityValidator.ElementCheck> checks) {
        Map<String, Field> annotatedFields = findAllAnnotatedFields(target.getClass());
        for (Field field : annotatedFields.values()) {
            CheckElementVisibility fieldAnn = field.getAnnotation(CheckElementVisibility.class);
            long timeout = (fieldAnn != null) ? fieldAnn.timeoutSeconds() : parentConfig.timeoutSeconds();
            boolean waitAll = (fieldAnn != null) ? fieldAnn.waitAll() : parentConfig.waitAll();
            checks.add(new ElementVisibilityValidator.ElementCheck(
                    target.getClass().getSimpleName() + "." + field.getName(),
                    readField(field, target),
                    timeout,
                    waitAll
            ));
        }
    }

    private void collectAnnotatedParameters(JoinPoint joinPoint,
                                            List<ElementVisibilityValidator.ElementCheck> checks) {
        if (!(joinPoint.getSignature() instanceof MethodSignature signature)) {
            return;
        }
        Method method = signature.getMethod();
        Annotation[][] paramAnnotations = method.getParameterAnnotations();
        Object[] args = joinPoint.getArgs();
        String[] paramNames = signature.getParameterNames();

        for (int i = 0; i < paramAnnotations.length && i < args.length; i++) {
            for (Annotation annotation : paramAnnotations[i]) {
                if (annotation instanceof CheckElementVisibility check) {
                    String name = (paramNames != null && i < paramNames.length && paramNames[i] != null)
                            ? paramNames[i]
                            : "arg" + i;
                    checks.add(new ElementVisibilityValidator.ElementCheck(
                            method.getName() + "(" + name + ")",
                            args[i],
                            check.timeoutSeconds(),
                            check.waitAll()
                    ));
                }
            }
        }
    }

    private Map<String, Field> findAllAnnotatedFields(Class<?> type) {
        Map<String, Field> fields = new LinkedHashMap<>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isAnnotationPresent(CheckElementVisibility.class)) {
                    fields.putIfAbsent(field.getName(), field);
                }
            }
            current = current.getSuperclass();
        }
        return fields;
    }

    private Field findField(Class<?> type, String fieldName) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private Object readField(Field field, Object target) {
        try {
            field.setAccessible(true);
            return field.get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read field '" + field.getName() + "' on " + target.getClass().getName(), e);
        }
    }

    private WebDriver resolveDriver(Object target) {
        if (target instanceof BasePage basePage && basePage.getDriver() != null) {
            return basePage.getDriver();
        }
        if (target instanceof WrapsDriver wrapsDriver && wrapsDriver.getWrappedDriver() != null) {
            return wrapsDriver.getWrappedDriver();
        }
        try {
            return webDriverProvider != null ? webDriverProvider.getIfAvailable() : null;
        } catch (Exception e) {
            log.debug("No active WebDriver bean available in current scope: {}", e.getMessage());
            return null;
        }
    }
}
