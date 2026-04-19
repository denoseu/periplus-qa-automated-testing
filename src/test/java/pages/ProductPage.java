package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ProductPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public String expectedProductName;
    public String expectedPrice;

    public ProductPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void searchProduct(String name) {
        dismissPreloader();

        WebElement searchInput;
        if (driver.manage().window().getSize().getWidth() <= 768) {
            searchInput = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("div.search-bar.mobilephone input[name='filter_name']")));
        } else {
            searchInput = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("div.search-bar-top input[name='filter_name']")));
        }

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView(true);", searchInput);
        wait.until(ExpectedConditions.elementToBeClickable(searchInput));

        searchInput.sendKeys(name + Keys.ENTER);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-area")));
    }

    public void clickFirstProduct() {
        dismissPreloader();

        expectedPrice = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".product-price"))).getText().trim();

        WebElement productTitle = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("h3 > a")));
        productTitle.click();

        expectedProductName = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("h2"))).getText().trim();
    }

    public void addToCart() {
        dismissPreloader();

        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button.btn.btn-add-to-cart")));

        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});", addBtn);

        sleep(400);

        js.executeScript("arguments[0].click();", addBtn);

        waitForCartChange();
    }

    private void waitForCartChange() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(12)).until(d -> {
                List<WebElement> modals = d.findElements(
                        By.cssSelector(".modal.show, .alert-success, .toast.show, .swal2-container"));
                if (modals.stream().anyMatch(WebElement::isDisplayed)) return true;

                List<WebElement> cartLinks = d.findElements(
                        By.cssSelector("a[href*='checkout/cart']"));
                for (WebElement a : cartLinks) {
                    String text = a.getText();
                    if (text != null && text.matches("(?s).*\\b[1-9]\\d*\\b.*")) return true;
                }
                return false;
            });
        } catch (Exception ignored) {
        }

        sleep(800);
    }

    private void dismissPreloader() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.preloader")));
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
