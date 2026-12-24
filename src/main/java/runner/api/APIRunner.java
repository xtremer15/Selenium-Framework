package runner.api;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.ITestContext;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = {"src/test/resources/features/api"},
        glue = {"ContextConfig", "Steps"},
        publish = false,
        plugin = {"pretty", "html:target/cucumber-reports/api.html"}
)
public class APIRunner extends AbstractTestNGCucumberTests {
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios(ITestContext context) {
        return super.scenarios(context);
    }
}
