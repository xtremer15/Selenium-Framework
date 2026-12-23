package Steps;

import Services.Service;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.Assert;

import java.util.Map;

@Slf4j
public class ServicesStep {

    @Autowired
    private Service service;

    @Given("i will mage a GET request")
    public void i_will_mage_a_get_request() {
        Map<String, Integer> params = Map.of(
                "_price_min", 10,
                "_price_max", 120,
                "_taxes", 15,
                "_categories_type", 3
        );

        String name = service.httpGET(params)
                .extract()
                .jsonPath()
                .getString("data[0].name");
        log.info("Extracted first product name: {}", name);
        Assert.assertNotNull(name, "Product name should not be null");
    }

    @And("i will do something {string}")
    public void i_will_do_something(String value) {
        log.info("Step value: {}", value);
        Assert.assertFalse(value.isBlank(), "Step value should not be blank");
    }
}
