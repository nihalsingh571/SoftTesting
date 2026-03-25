import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.*;

public class SauceDemoTest {

    WebDriver driver;

    @BeforeClass
    public void setup() throws InterruptedException {

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        driver.get("https://www.saucedemo.com/");

        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        Thread.sleep(2000);
    }

    // LOGIN TEST
    @Test(priority = 1)
    public void loginTest() {

        Assert.assertTrue(driver.getCurrentUrl().contains("inventory"));
    }

    // ADD PRODUCT
    @Test(priority = 2)
    public void addProductToCart() {

        driver.findElement(By.id("add-to-cart-sauce-labs-backpack")).click();

        String cartBadge =
                driver.findElement(By.className("shopping_cart_badge")).getText();

        Assert.assertEquals(cartBadge, "1");
    }

    // SORT TEST
    @Test(priority = 3)
    public void sortingTest() {

        Select sort = new Select(
                driver.findElement(By.className("product_sort_container")));

        sort.selectByValue("lohi");

        String firstPrice =
                driver.findElements(By.className("inventory_item_price")).get(0).getText();

        String lastPrice =
                driver.findElements(By.className("inventory_item_price")).get(5).getText();

        double first = Double.parseDouble(firstPrice.replace("$",""));
        double last = Double.parseDouble(lastPrice.replace("$",""));

        Assert.assertTrue(first <= last);
    }

    // CHECKOUT TEST
    @Test(priority = 4)
    public void checkoutTest() throws InterruptedException {

        driver.findElement(By.id("add-to-cart-sauce-labs-bike-light")).click();

        driver.findElement(By.className("shopping_cart_link")).click();

        driver.findElement(By.id("checkout")).click();

        driver.findElement(By.id("first-name")).sendKeys("Nihal");
        driver.findElement(By.id("last-name")).sendKeys("Singh");
        driver.findElement(By.id("postal-code")).sendKeys("140401");

        driver.findElement(By.id("continue")).click();
        driver.findElement(By.id("finish")).click();

        String message =
                driver.findElement(By.className("complete-header")).getText();

        Assert.assertTrue(message.contains("Thank you"));

        Thread.sleep(2000);

        driver.get("https://www.saucedemo.com/inventory.html");
    }

    // LOGOUT TEST
    @Test(priority = 5)
    public void logoutTest() throws InterruptedException {

        driver.findElement(By.id("react-burger-menu-btn")).click();

        Thread.sleep(1000);

        driver.findElement(By.id("logout_sidebar_link")).click();

        Assert.assertTrue(driver.getCurrentUrl().contains("saucedemo"));
    }

    @AfterClass
    public void close() {

        driver.quit();
    }
}