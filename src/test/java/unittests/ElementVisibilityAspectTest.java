package unittests;

import Annotations.CheckElementVisibility;
import Annotations.ElementVisibilityAspect;
import Annotations.ElementVisibilityException;
import Utils.Interfaces.Button;
import Utils.factory.ExtendedPageFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsDriver;
import org.openqa.selenium.support.FindBy;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ElementVisibilityAspectTest {

    @Configuration
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    static class AopTestConfig {
        @Bean
        ElementVisibilityAspect elementVisibilityAspect(ObjectProvider<WebDriver> driverProvider) {
            return new ElementVisibilityAspect(driverProvider);
        }

        @Bean
        DemoPage demoPage() {
            return new DemoPage();
        }

        @Bean
        ClassAnnotatedPage classAnnotatedPage() {
            return new ClassAnnotatedPage();
        }
    }

    static class DemoPage implements WrapsDriver {
        private WebDriver driver;

        @CheckElementVisibility(timeoutSeconds = 0)
        @FindBy(id = "header")
        Button headerBtn;

        @CheckElementVisibility(timeoutSeconds = 0)
        @FindBy(id = "footer")
        Button footerBtn;

        @CheckElementVisibility(timeoutSeconds = 0)
        @FindBy(css = ".card")
        List<Button> cards;

        @FindBy(id = "hidden-btn")
        @CheckElementVisibility(timeoutSeconds = 0)
        Button hiddenBtn;

        @FindBy(id = "extra")
        Button extraBtn;

        void bind(WebDriver driver) {
            this.driver = driver;
            ExtendedPageFactory.initElements(driver, this);
        }

        @Override
        public WebDriver getWrappedDriver() {
            return driver;
        }

        /** Checks multiple explicitly named fields via Spring AOP */
        @CheckElementVisibility(elements = {"headerBtn", "footerBtn", "cards"}, timeoutSeconds = 0)
        public String actWithNamedElements() {
            return "ok-named";
        }

        /** Checks ALL @CheckElementVisibility-annotated fields on this page (headerBtn, footerBtn, cards, hiddenBtn) */
        @CheckElementVisibility(timeoutSeconds = 0)
        public String actWithAllAnnotatedFields() {
            return "ok-all";
        }

        /** Checks multiple annotated method parameters via Spring AOP */
        public String actWithAnnotatedParams(
                @CheckElementVisibility(timeoutSeconds = 0) WebElement first,
                @CheckElementVisibility(timeoutSeconds = 0) List<WebElement> list) {
            return "ok-params";
        }
    }

    @CheckElementVisibility(timeoutSeconds = 0)
    static class ClassAnnotatedPage implements WrapsDriver {
        private WebDriver driver;

        @CheckElementVisibility(timeoutSeconds = 0)
        @FindBy(id = "a")
        Button firstBtn;

        @CheckElementVisibility(timeoutSeconds = 0)
        @FindBy(id = "b")
        Button secondBtn;

        void bind(WebDriver driver) {
            this.driver = driver;
            ExtendedPageFactory.initElements(driver, this);
        }

        @Override
        public WebDriver getWrappedDriver() {
            return driver;
        }

        public String doWork() {
            return "class-ok";
        }
    }

    @Test
    public void testMethodAnnotationChecksMultipleNamedElementsAndLists() {
        StubElement header = new StubElement(true);
        StubElement footer = new StubElement(true);
        StubElement card1 = new StubElement(true);
        StubElement card2 = new StubElement(true);
        StubElement hidden = new StubElement(false);

        WebDriver driver = createFakeDriver(Map.of(
                By.id("header"), List.of(header),
                By.id("footer"), List.of(footer),
                By.cssSelector(".card"), List.of(card1, card2),
                By.id("hidden-btn"), List.of(hidden)
        ));

        try (var ctx = new AnnotationConfigApplicationContext(AopTestConfig.class)) {
            DemoPage page = ctx.getBean(DemoPage.class);
            page.bind(driver);

            // Named elements are all visible -> passes
            Assert.assertEquals(page.actWithNamedElements(), "ok-named");

            // Hide footer + card2 -> fails and reports BOTH invisible elements
            footer.displayed = false;
            card2.displayed = false;
            try {
                page.actWithNamedElements();
                Assert.fail("Expected ElementVisibilityException when multiple named elements are hidden");
            } catch (ElementVisibilityException e) {
                Assert.assertEquals(e.getFailedElements().size(), 2);
                Assert.assertTrue(e.getMessage().contains("footerBtn"));
                Assert.assertTrue(e.getMessage().contains("cards"));
            }
        }
    }

    @Test
    public void testMethodAnnotationWithNoArgsChecksAllAnnotatedFieldsOnPage() {
        StubElement header = new StubElement(true);
        StubElement footer = new StubElement(true);
        StubElement card = new StubElement(true);
        StubElement hidden = new StubElement(false);

        WebDriver driver = createFakeDriver(Map.of(
                By.id("header"), List.of(header),
                By.id("footer"), List.of(footer),
                By.cssSelector(".card"), List.of(card),
                By.id("hidden-btn"), List.of(hidden)
        ));

        try (var ctx = new AnnotationConfigApplicationContext(AopTestConfig.class)) {
            DemoPage page = ctx.getBean(DemoPage.class);
            page.bind(driver);

            // hiddenBtn is false -> fails automatically because it has @CheckElementVisibility
            Assert.assertThrows(ElementVisibilityException.class, page::actWithAllAnnotatedFields);

            // Make hiddenBtn visible -> all 4 annotated fields now pass
            hidden.displayed = true;
            Assert.assertEquals(page.actWithAllAnnotatedFields(), "ok-all");
        }
    }

    @Test
    public void testParameterLevelAnnotationChecksMultipleParameters() {
        StubElement first = new StubElement(true);
        StubElement listItem1 = new StubElement(true);
        StubElement listItem2 = new StubElement(false);

        try (var ctx = new AnnotationConfigApplicationContext(AopTestConfig.class)) {
            DemoPage page = ctx.getBean(DemoPage.class);

            Assert.assertThrows(
                    ElementVisibilityException.class,
                    () -> page.actWithAnnotatedParams(first, List.of(listItem1, listItem2))
            );

            listItem2.displayed = true;
            Assert.assertEquals(page.actWithAnnotatedParams(first, List.of(listItem1, listItem2)), "ok-params");
        }
    }

    @Test
    public void testClassLevelAnnotationChecksAllAnnotatedFieldsBeforeAnyPublicMethod() {
        StubElement a = new StubElement(true);
        StubElement b = new StubElement(false);

        WebDriver driver = createFakeDriver(Map.of(
                By.id("a"), List.of(a),
                By.id("b"), List.of(b)
        ));

        try (var ctx = new AnnotationConfigApplicationContext(AopTestConfig.class)) {
            ClassAnnotatedPage page = ctx.getBean(ClassAnnotatedPage.class);
            page.bind(driver);

            Assert.assertThrows(ElementVisibilityException.class, page::doWork);

            b.displayed = true;
            Assert.assertEquals(page.doWork(), "class-ok");
        }
    }

    @Test
    public void testFieldLevelProxyEnforcesVisibilityOnDirectElementCall() {
        StubElement hidden = new StubElement(false);
        WebDriver driver = createFakeDriver(Map.of(By.id("hidden-btn"), List.of(hidden)));

        DemoPage plainPage = new DemoPage();
        plainPage.bind(driver);

        // Calling click() directly on a @CheckElementVisibility field fails when hidden
        Assert.assertThrows(ElementVisibilityException.class, () -> plainPage.hiddenBtn.click());
        Assert.assertFalse(hidden.clicked);

        // Once visible, click() succeeds
        hidden.displayed = true;
        plainPage.hiddenBtn.click();
        Assert.assertTrue(hidden.clicked);
    }

    private static WebDriver createFakeDriver(Map<By, List<WebElement>> dom) {
        return (WebDriver) Proxy.newProxyInstance(
                ElementVisibilityAspectTest.class.getClassLoader(),
                new Class<?>[]{WebDriver.class, JavascriptExecutor.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findElement" -> {
                        List<WebElement> found = dom.getOrDefault((By) args[0], List.of());
                        if (found.isEmpty()) {
                            throw new NoSuchElementException("Not found: " + args[0]);
                        }
                        yield found.get(0);
                    }
                    case "findElements" -> dom.getOrDefault((By) args[0], List.of());
                    case "executeScript" -> null;
                    case "toString" -> "FakeWebDriver";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> null;
                }
        );
    }

    private static class StubElement implements WebElement {
        boolean displayed;
        boolean clicked;

        StubElement(boolean displayed) {
            this.displayed = displayed;
        }

        @Override public void click() { this.clicked = true; }
        @Override public void submit() {}
        @Override public void sendKeys(CharSequence... keysToSend) {}
        @Override public void clear() {}
        @Override public String getTagName() { return "button"; }
        @Override public String getAttribute(String name) { return null; }
        @Override public boolean isSelected() { return false; }
        @Override public boolean isEnabled() { return true; }
        @Override public String getText() { return "btn"; }
        @Override public List<WebElement> findElements(By by) { return List.of(); }
        @Override public WebElement findElement(By by) { throw new NoSuchElementException("none"); }
        @Override public boolean isDisplayed() { return displayed; }
        @Override public Point getLocation() { return new Point(0, 0); }
        @Override public Dimension getSize() { return new Dimension(100, 30); }
        @Override public Rectangle getRect() { return new Rectangle(0, 0, 30, 100); }
        @Override public String getCssValue(String propertyName) { return ""; }
        @Override public <X> X getScreenshotAs(OutputType<X> target) { return null; }
    }
}
