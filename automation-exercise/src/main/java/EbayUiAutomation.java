import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class EbayUiAutomation {

    public static void main(String[] args) {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        // options.addArguments("--headless=new");

        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        try {
            driver.get("https://www.ebay.com");

            try {
                WebElement cookieBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[contains(.,'Accept')] | //button[contains(.,'Agree')]")));
                cookieBtn.click();
            } catch (TimeoutException e) {
                System.out.println("Cookie popup not displayed.");
            }

            WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gh-ac")));
            searchBox.sendKeys("book");
            driver.findElement(By.id("gh-btn")).click();

            List<WebElement> firstResults = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                    By.cssSelector("ul.srp-results li.s-item a.s-item__link")));

            if (firstResults.isEmpty()) {
                throw new RuntimeException("No search results found.");
            }

            String currentWindow = driver.getWindowHandle();
            firstResults.get(0).click();

            for (String handle : driver.getWindowHandles()) {
                if (!handle.equals(currentWindow)) {
                    driver.switchTo().window(handle);
                    break;
                }
            }

            WebElement addToCart = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[@id='atcBtn_btn_1'] | " +
                             "//button[@id='atcBtn_btn_1'] | " +
                             "//span[normalize-space()='Add to cart']/ancestor::a[1] | " +
                             "//span[normalize-space()='Add to cart']/ancestor::button[1]")));
            addToCart.click();

            WebElement cartCount = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gh-cart-n")));
            String countText = cartCount.getText().trim();

            if (!countText.isEmpty() && Integer.parseInt(countText) >= 1) {
                System.out.println("PASS: Item added to cart successfully. Cart count = " + countText);
            } else {
                throw new RuntimeException("FAIL: Cart count not updated correctly.");
            }

        } catch (Exception e) {
            System.out.println("TEST FAILED: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
        }
    }
}
