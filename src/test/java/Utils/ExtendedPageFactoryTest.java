package Utils;

import HTMLElements.Interfaces.Input;
import Utils.Interfaces.Button;
import Utils.WrapperWebElementImpl.WrapperWebElement;
import Utils.factory.ExtendedPageFactory;
import elementHighLighter.ElementHighlighter;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExtendedPageFactoryTest {

    static class SamplePage {
        @FindBy(id = "submit-btn")
        Button submitButton;

        @FindBy(id = "search-box")
        Input searchInput;

        @FindBy(id = "missing-el")
        WrapperWebElement missingElement;

        @FindBy(css = ".item-btn")
        List<Button> itemButtons;

        @FindBy(css = ".empty-list")
        List<Button> emptyButtons;
    }

    @Test
    public void testCustomElementProxiesAndLists() {
        List<String> executedScripts = new ArrayList<>();
        StubWebElement submitEl = new StubWebElement("button", "Submit");
        StubWebElement searchEl = new StubWebElement("input", "");
        StubWebElement item1 = new StubWebElement("button", "One");
        StubWebElement item2 = new StubWebElement("button", "Two");

        Map<By, List<WebElement>> dom = new HashMap<>();
        dom.put(By.id("submit-btn"), List.of(submitEl));
        dom.put(By.id("search-box"), List.of(searchEl));
        dom.put(By.cssSelector(".item-btn"), List.of(item1, item2));

        WebDriver fakeDriver = createFakeDriver(dom, executedScripts);
        SamplePage page = ExtendedPageFactory.initElements(fakeDriver, SamplePage.class);

        // Button proxy scrolls into view and clicks
        page.submitButton.click();
        Assert.assertTrue(submitEl.clicked, "Button should be clicked");
        Assert.assertTrue(executedScripts.stream().anyMatch(s -> s.contains("scrollIntoView")),
                "ButtonEle.click() should scroll element into view");

        // Input proxy types via sendKeys and custom simulateUserTyping
        page.searchInput.sendKeys("hello");
        Assert.assertEquals(searchEl.typedText.toString(), "hello");
        page.searchInput.clear();
        page.searchInput.simulateUserTyping("hi");
        Assert.assertEquals(searchEl.typedText.toString(), "hi");

        // List<Button> wraps every element
        Assert.assertEquals(page.itemButtons.size(), 2);
        Assert.assertEquals(page.itemButtons.get(0).getText(), "One");
        page.itemButtons.get(1).click();
        Assert.assertTrue(item2.clicked);

        // Empty List<Button> returns empty list instead of throwing
        Assert.assertTrue(page.emptyButtons.isEmpty());
        Assert.assertEquals(page.emptyButtons.size(), 0);

        // Missing element: deferred methods do not crash, standard methods throw real NoSuchElementException
        Assert.assertFalse(page.missingElement.isPresent());
        Assert.assertFalse(page.missingElement.isVisible());
        Assert.assertTrue(page.missingElement.toString().contains("Proxy element for:"));
        Assert.assertThrows(NoSuchElementException.class, () -> page.missingElement.click());
    }

    @Test
    public void testElementHighlighterWithSelenium4Decorator() {
        List<String> executedScripts = new ArrayList<>();
        StubWebElement btn = new StubWebElement("button", "Save");
        Map<By, List<WebElement>> dom = Map.of(By.id("save"), List.of(btn));

        WebDriver rawDriver = createFakeDriver(dom, executedScripts);
        WebDriver decorated = ElementHighlighter.decorate(rawDriver, "yellow");

        WebElement found = decorated.findElement(By.id("save"));
        found.click();

        Assert.assertTrue(btn.clicked, "Decorated element click should delegate to underlying element");
        Assert.assertTrue(
                executedScripts.stream().anyMatch(s -> s.contains("backgroundColor")),
                "ElementHighlighter listener should execute backgroundColor highlight JS"
        );
    }

    @Test
    public void testSpringContextsLoadCleanly() {
        try (var apiCtx = new org.springframework.context.annotation.AnnotationConfigApplicationContext(ContextConfig.API.ConfigAPI.class)) {
            Assert.assertTrue(apiCtx.containsBeanDefinition("service"), "ConfigAPI should register service bean");
        }
        try (var uiCtx = new org.springframework.context.annotation.AnnotationConfigApplicationContext(ContextConfig.UI.ConfigUI.class)) {
            Assert.assertTrue(uiCtx.containsBeanDefinition("webDriver"), "ConfigUI should register webDriver bean");
            Assert.assertTrue(uiCtx.containsBeanDefinition("loginPage"), "ConfigUI should register loginPage bean");
            Assert.assertTrue(uiCtx.containsBeanDefinition("cartPage"), "ConfigUI should register cartPage bean");
        }
    }

    private static WebDriver createFakeDriver(Map<By, List<WebElement>> dom, List<String> executedScripts) {
        return (WebDriver) Proxy.newProxyInstance(
                ExtendedPageFactoryTest.class.getClassLoader(),
                new Class<?>[]{WebDriver.class, JavascriptExecutor.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findElement" -> {
                        By by = (By) args[0];
                        List<WebElement> list = dom.getOrDefault(by, List.of());
                        if (list.isEmpty()) {
                            throw new NoSuchElementException("Not found: " + by);
                        }
                        yield list.get(0);
                    }
                    case "findElements" -> dom.getOrDefault((By) args[0], List.of());
                    case "executeScript" -> {
                        executedScripts.add(String.valueOf(args[0]));
                        yield null;
                    }
                    case "toString" -> "FakeWebDriver";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> null;
                }
        );
    }

    private static class StubWebElement implements WebElement {
        private final String tagName;
        private final String text;
        final StringBuilder typedText = new StringBuilder();
        boolean clicked;

        StubWebElement(String tagName, String text) {
            this.tagName = tagName;
            this.text = text;
        }

        @Override public void click() { this.clicked = true; }
        @Override public void submit() {}
        @Override public void sendKeys(CharSequence... keysToSend) {
            for (CharSequence cs : keysToSend) {
                typedText.append(cs);
            }
        }
        @Override public void clear() { typedText.setLength(0); }
        @Override public String getTagName() { return tagName; }
        @Override public String getAttribute(String name) { return "value".equals(name) ? typedText.toString() : null; }
        @Override public String getDomProperty(String name) { return "value".equals(name) ? typedText.toString() : text; }
        @Override public boolean isSelected() { return false; }
        @Override public boolean isEnabled() { return true; }
        @Override public String getText() { return text; }
        @Override public List<WebElement> findElements(By by) { return List.of(); }
        @Override public WebElement findElement(By by) { throw new NoSuchElementException("No child: " + by); }
        @Override public boolean isDisplayed() { return true; }
        @Override public Point getLocation() { return new Point(0, 0); }
        @Override public Dimension getSize() { return new Dimension(100, 30); }
        @Override public Rectangle getRect() { return new Rectangle(0, 0, 30, 100); }
        @Override public String getCssValue(String propertyName) { return "transparent"; }
        @Override public <X> X getScreenshotAs(OutputType<X> target) { return null; }
    }
}
