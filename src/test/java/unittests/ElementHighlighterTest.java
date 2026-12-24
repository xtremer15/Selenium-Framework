package unittests;

import elementHighLighter.ElementHighlighter;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.UnhandledAlertException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ThreadGuard;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ElementHighlighterTest {

    @Test
    public void testHighlightsAndRestoresOriginalColorAcrossEvents() {
        List<Object[]> scriptCalls = new ArrayList<>();
        StubElement input = new StubElement("rgb(255, 255, 255)");
        StubElement button = new StubElement("rgb(240, 240, 240)");

        WebDriver raw = createFakeDriver(Map.of(By.id("input"), input, By.id("btn"), button), scriptCalls);
        WebDriver driver = ThreadGuard.protect(ElementHighlighter.decorate(raw, "yellow", true));

        WebElement foundInput = driver.findElement(By.id("input"));
        foundInput.clear();
        foundInput.sendKeys("hello");

        WebElement foundBtn = driver.findElement(By.id("btn"));
        foundBtn.click();

        Assert.assertTrue(input.cleared, "clear() should delegate to underlying element");
        Assert.assertEquals(input.typed.toString(), "hello", "sendKeys() should delegate to underlying element");
        Assert.assertTrue(button.clicked, "click() should delegate to underlying element");

        Assert.assertTrue(
                scriptCalls.stream().anyMatch(args -> "yellow".equals(args[2])),
                "Expected highlight color 'yellow' to be applied via JS"
        );
        Assert.assertTrue(
                scriptCalls.stream().anyMatch(args -> "rgb(255, 255, 255)".equals(args[2])),
                "Expected previous element's original backgroundColor to be restored"
        );
    }

    @Test
    public void testHighlightOnFindDisabledOnlyHighlightsInteractions() {
        List<Object[]> scriptCalls = new ArrayList<>();
        StubElement button = new StubElement("transparent");

        WebDriver raw = createFakeDriver(Map.of(By.id("btn"), button), scriptCalls);
        WebDriver driver = ElementHighlighter.decorate(raw, "pink", false);

        WebElement foundBtn = driver.findElement(By.id("btn"));
        Assert.assertTrue(scriptCalls.isEmpty(), "findElement should not highlight when highlightOnFind=false");

        foundBtn.click();
        Assert.assertTrue(button.clicked);
        Assert.assertEquals(scriptCalls.size(), 1, "click() should trigger highlight once");
        Assert.assertEquals(scriptCalls.get(0)[2], "pink");
    }

    @Test
    public void testSwallowsStaleAndAlertExceptionsWithoutFailingAction() {
        List<Object[]> scriptCalls = new ArrayList<>();
        StubElement staleEl = new StubElement("transparent") {
            @Override
            public String getCssValue(String propertyName) {
                throw new StaleElementReferenceException("stale");
            }
        };
        StubElement alertEl = new StubElement("transparent") {
            @Override
            public String getCssValue(String propertyName) {
                throw new UnhandledAlertException("unexpected alert");
            }
        };

        WebDriver raw = createFakeDriver(Map.of(By.id("stale"), staleEl, By.id("alert"), alertEl), scriptCalls);
        WebDriver driver = ElementHighlighter.decorate(raw, "yellow");

        driver.findElement(By.id("stale")).click();
        driver.findElement(By.id("alert")).click();

        Assert.assertTrue(staleEl.clicked, "Stale highlight error must not abort click()");
        Assert.assertTrue(alertEl.clicked, "Alert highlight error must not abort click()");
    }

    private static WebDriver createFakeDriver(Map<By, WebElement> dom, List<Object[]> scriptCalls) {
        return (WebDriver) Proxy.newProxyInstance(
                ElementHighlighterTest.class.getClassLoader(),
                new Class<?>[]{WebDriver.class, JavascriptExecutor.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findElement" -> {
                        WebElement el = dom.get((By) args[0]);
                        if (el == null) {
                            throw new NoSuchElementException("Not found: " + args[0]);
                        }
                        yield el;
                    }
                    case "executeScript" -> {
                        Object[] varargs = (Object[]) args[1];
                        scriptCalls.add(new Object[]{args[0], varargs[0], varargs[1]});
                        yield null;
                    }
                    case "toString" -> "FakeWebDriver";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> null;
                }
        );
    }

    private static class StubElement implements WebElement {
        private final String origBg;
        final StringBuilder typed = new StringBuilder();
        boolean clicked;
        boolean cleared;

        StubElement(String origBg) {
            this.origBg = origBg;
        }

        @Override public void click() { this.clicked = true; }
        @Override public void submit() {}
        @Override public void sendKeys(CharSequence... keysToSend) {
            for (CharSequence cs : keysToSend) {
                typed.append(cs);
            }
        }
        @Override public void clear() { this.cleared = true; typed.setLength(0); }
        @Override public String getTagName() { return "div"; }
        @Override public String getAttribute(String name) { return null; }
        @Override public boolean isSelected() { return false; }
        @Override public boolean isEnabled() { return true; }
        @Override public String getText() { return ""; }
        @Override public List<WebElement> findElements(By by) { return List.of(); }
        @Override public WebElement findElement(By by) { throw new NoSuchElementException("none"); }
        @Override public boolean isDisplayed() { return true; }
        @Override public Point getLocation() { return new Point(0, 0); }
        @Override public Dimension getSize() { return new Dimension(10, 10); }
        @Override public Rectangle getRect() { return new Rectangle(0, 0, 10, 10); }
        @Override public String getCssValue(String propertyName) { return origBg; }
        @Override public <X> X getScreenshotAs(OutputType<X> target) { return null; }
    }
}
