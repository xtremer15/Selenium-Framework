package Pages;

import ContextConfig.UI.BasePage;
import HTMLElements.Interfaces.Input;
import Utils.Interfaces.Button;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

@Slf4j
public class LoginPage extends BasePage {

    @FindBy(id = "search_query_top")
    private Input searchInput;

    @FindBy(css = "#contact-link > a")
    private Button contactBtn;

    @FindBy(css = "#homefeatured li")
    private List<WebElement> productsList;

    @FindBy(id = "shoppingCartLink")
    private Button shoppingCartBtn;

    private final By contact = By.cssSelector("#contact-link > a");

    public By getContact() {
        return contact;
    }

    public void clickShoppingCart() {
        webDriverWait.until(ExpectedConditions.elementToBeClickable(shoppingCartBtn));
        shoppingCartBtn.click();
    }

    public WebElement findEle(By ele) {
        return getDriver().findElement(ele);
    }

    public void clickContact() {
        contactBtn.click();
    }

    public int getProductsCount() {
        log.info("Found {} products", productsList.size());
        return productsList.size();
    }

    public void typeText(String textToType) {
        searchInput.simulateUserTyping(textToType);
    }
}
