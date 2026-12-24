package runner.ui;

import io.cucumber.junit.Cucumber;
//import io.cucumber.junit.CucumberOptions;
import io.cucumber.testng.CucumberOptions;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import org.testng.ITestContext;
import org.testng.annotations.DataProvider;
//import org.junit.runner.RunWith;


//@RunWith(Cucumber.class)
@CucumberOptions(
        features = {"src/test/resources/features/ui"},
        glue = {"ContextConfig", "Steps"},
        publish = false,
        plugin = {"pretty", "junit:target/junit-reports/ui.xml", "json:target/cucumber/cucumber-reports.json"}
)
public class UiRunner extends AbstractTestNGCucumberTests {
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios(ITestContext context) {
        return super.scenarios(context);
    }
}

