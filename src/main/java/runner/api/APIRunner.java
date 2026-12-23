package runner.api;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.ITestContext;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = {"src/test/resources/features/api"},
        glue = {"ContextConfig.API", "Steps"},
        publish = false,
        plugin = {
                "pretty",
                "json:target/cucumber/api-report.json",
                "html:target/cucumber/api-report.html"
        }
)
public class APIRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios(ITestContext context) {
        return super.scenarios(context);
    }
}
