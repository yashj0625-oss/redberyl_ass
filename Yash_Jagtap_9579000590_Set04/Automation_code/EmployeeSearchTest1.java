import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class EmployeeSearchTest1 {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeMethod
    public void setup() {

        driver = new ChromeDriver();

        driver.manage().window().maximize();

        driver.get(System.getenv("APP_URL"));

        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test
    public void test1_EmployeeSearchAndTeamFilter() {

        // 1. Enter search text
        WebElement search = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='search']")
            )
        );

        search.clear();
        search.sendKeys(" RAO ");

        // 2. Select QA team
        WebElement team = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-testid='team']")
            )
        );

        Select select = new Select(team);
        select.selectByValue("qa");

        // 3. Click Apply
        wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-testid='apply-filters']")
            )
        ).click();

        // 4. Expected result
        List<String> expectedNames = Arrays.asList("Asha Rao");

        // 5. Wait for asynchronous results
        wait.until(driver -> {

            List<String> names = driver.findElements(
                By.cssSelector("[data-testid='employee-name']")
            ).stream()
             .map(WebElement::getText)
             .collect(Collectors.toList());

            String count = driver.findElement(
                By.cssSelector("[data-testid='result-count']")
            ).getText();

            return names.equals(expectedNames) && count.equals("1");
        });

        // 6. Verify employee name
        List<String> actualNames = driver.findElements(
            By.cssSelector("[data-testid='employee-name']")
        ).stream()
         .map(WebElement::getText)
         .collect(Collectors.toList());

        Assert.assertEquals(actualNames, expectedNames);

        // 7. Verify result count
        String actualCount = driver.findElement(
            By.cssSelector("[data-testid='result-count']")
        ).getText();

        Assert.assertTrue(actualCount.matches("\\d+"));

        Assert.assertEquals(actualCount, "1");

        System.out.println("Employee Name: " + actualNames);
        System.out.println("Result Count: " + actualCount);
        System.out.println("Test 1 Passed Successfully!");
    }

    @AfterMethod
    public void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}