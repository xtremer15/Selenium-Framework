package runner.ui;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.ITestContext;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = {"src/test/resources/features/ui"},
        glue = {"ContextConfig.UI", "Steps"},
        publish = false,
        plugin = {
                "pretty",
                "json:target/cucumber/ui-report.json",
                "html:target/cucumber/ui-report.html"
        }
)
public class UiRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios(ITestContext context) {
        return super.scenarios(context);
    }
}
