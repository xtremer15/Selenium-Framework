package Pages;

import ContextConfig.UI.BasePage;
import Utils.Interfaces.Button;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.support.FindBy;

@Slf4j
public class CartPage extends BasePage {

    @FindBy(css = ".shopping_cart>a")
    private Button cartButton;

    public void clickCartButton() {
        log.info("Clicking cart button");
        cartButton.click();
    }
}
