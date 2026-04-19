import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.LoginPage;
import pages.ProductPage;
import utils.ConfigReader;

import java.time.Duration;
import java.util.logging.Logger;

/**
 * Automated test for TC-CART-015 (Scenario B, Step 2.2).
 *
 * Flow:
 *   1. Open Google Chrome in a new window
 *   2. Navigate to https://www.periplus.com/
 *   3. Enter a login and password
 *   4. Find one product
 *   5. Add one product to the cart
 *   6. Verify the product has been successfully added to the cart
 */
public class PeriplusCartTest {

    private static final Logger LOG = Logger.getLogger(PeriplusCartTest.class.getName());

    private WebDriver driver;
    private WebDriverWait wait;
    private String baseUrl;

    @BeforeMethod
    public void setUp() {
        baseUrl = ConfigReader.get("baseUrl");

        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--new-window");
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.manage().window().maximize();

        LOG.info("Opening Periplus at " + baseUrl);
        driver.get(baseUrl);
    }

    @Test(description = "TC-CART-015: log in, find a product, add it to the cart, verify it's in the cart")
    public void testAddProductToCart() {
        String email        = ConfigReader.get("email");
        String password     = ConfigReader.get("password");
        String productName  = ConfigReader.get("productName");
        String expectedQty  = ConfigReader.get("expectedQty");

        LOG.info("Step 1: logging in as " + email);
        new LoginPage(driver, wait).login(email, password);

        LOG.info("Step 2: searching for product \"" + productName + "\"");
        ProductPage productPage = new ProductPage(driver, wait);
        productPage.searchProduct(productName);

        LOG.info("Step 3: opening the first matching product");
        productPage.clickFirstProduct();
        String expectedProductName = productPage.expectedProductName;
        String expectedPrice       = productPage.expectedPrice;
        LOG.info("Selected product: \"" + expectedProductName + "\" @ " + expectedPrice);

        LOG.info("Step 4: adding the product to the cart");
        productPage.addToCart();

        LOG.info("Step 5: opening the cart to verify the product is there");
        CartPage cart = new CartPage(driver, wait);
        cart.open();

        boolean present = cart.containsProduct(expectedProductName);
        Assert.assertTrue(present,
                "Product \"" + expectedProductName + "\" was NOT found in the cart.");
        LOG.info("VERIFIED: product is present in the cart.");

        String actualQty = cart.getQuantityFor(expectedProductName);
        Assert.assertEquals(actualQty, expectedQty,
                "Quantity mismatch for \"" + expectedProductName + "\"");
        LOG.info("VERIFIED: quantity = " + actualQty);

        String actualPrice = cart.getPriceFor(expectedProductName);
        Assert.assertNotNull(actualPrice, "Price not visible in the cart row.");
        Assert.assertTrue(actualPrice.contains(expectedPrice),
                "Price mismatch. Expected to contain: " + expectedPrice + ", but was: " + actualPrice);
        LOG.info("VERIFIED: price = " + actualPrice);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
