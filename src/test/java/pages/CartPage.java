package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class CartPage {
    private static final String CART_URL = "https://www.periplus.com/checkout/cart";

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CartPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void open() {
        driver.get(CART_URL);
        dismissPreloader();
    }

    public boolean containsProduct(String productName) {
        if (hasProductRow(productName)) return true;

        // One retry with a refresh — covers the race where the server hasn't
        // flushed the cart session yet when we first land on the cart page.
        sleep(1500);
        driver.navigate().refresh();
        dismissPreloader();
        return hasProductRow(productName);
    }

    public String getQuantityFor(String productName) {
        for (WebElement row : driver.findElements(By.cssSelector(".row-cart-product"))) {
            String name = row.findElement(
                    By.cssSelector("p.product-name.limit-lines")).getText().trim();
            if (name.equalsIgnoreCase(productName)) {
                return row.findElement(
                        By.cssSelector("input.input-number.text-center")).getAttribute("value");
            }
        }
        return null;
    }

    public String getPriceFor(String productName) {
        for (WebElement row : driver.findElements(By.cssSelector(".row-cart-product"))) {
            String name = row.findElement(
                    By.cssSelector("p.product-name.limit-lines")).getText().trim();
            if (name.equalsIgnoreCase(productName)) {
                return row.findElement(
                        By.xpath(".//div[contains(text(), 'Rp')]")).getText().trim();
            }
        }
        return null;
    }

    private boolean hasProductRow(String productName) {
        List<WebElement> names = driver.findElements(
                By.cssSelector("p.product-name.limit-lines"));
        return names.stream()
                .anyMatch(el -> el.getText().trim().equalsIgnoreCase(productName));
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
