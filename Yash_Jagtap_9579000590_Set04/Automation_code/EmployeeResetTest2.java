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

public class EmployeeResetTest2 {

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
    public void test2_ResetEmployeeFilters() {

        // Step 1: Enter search text "zzz"
        WebElement search = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='search']")
            )
        );

        search.clear();
        search.sendKeys("zzz");

        // Step 2: Select DevOps team
        WebElement team = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-testid='team']")
            )
        );

        Select select = new Select(team);
        select.selectByValue("devops");

        // Step 3: Click Apply
        wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-testid='apply-filters']")
            )
        ).click();

        // Step 4: Verify zero results and empty state
        By employeeNames =
            By.cssSelector("[data-testid='employee-name']");

        By resultCount =
            By.cssSelector("[data-testid='result-count']");

        By emptyState =
            By.cssSelector("[data-testid='empty-state']");

        wait.until(driver ->
            driver.findElement(resultCount).getText().equals("0")
            && driver.findElements(employeeNames).isEmpty()
            && driver.findElement(emptyState).getText()
                    .equals("No employees found")
        );

        Assert.assertTrue(
            driver.findElements(employeeNames).isEmpty(),
            "Employee rows should not be displayed!"
        );

        Assert.assertEquals(
            driver.findElement(resultCount).getText(),
            "0"
        );

        Assert.assertEquals(
            driver.findElement(emptyState).getText(),
            "No employees found"
        );

        // Step 5: Click Reset
        wait.until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-testid='reset-filters']")
            )
        ).click();

        // Expected five employee names in ascending order
        List<String> expectedNames = Arrays.asList(
            "Asha Rao",
            "Employee 2",
            "Employee 3",
            "Employee 4",
            "Employee 5"
        );

        // Step 6: Wait for all employees to appear
        wait.until(driver -> {

            List<String> names = driver.findElements(employeeNames)
                .stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());

            String count = driver.findElement(resultCount).getText();

            return names.size() == 5 && count.equals("5");
        });

        // Step 7: Verify all five employee names
        List<String> actualNames = driver.findElements(employeeNames)
            .stream()
            .map(WebElement::getText)
            .collect(Collectors.toList());

        Assert.assertEquals(
            actualNames.size(),
            5,
            "Exactly five employees should be displayed!"
        );

        Assert.assertEquals(
            actualNames,
            expectedNames,
            "Employee names should be in ascending order!"
        );

        // Step 8: Verify result count
        String actualCount =
            driver.findElement(resultCount).getText();

        Assert.assertTrue(actualCount.matches("\\d+"));

        Assert.assertEquals(actualCount, "5");

        // Step 9: Verify search field is blank
        Assert.assertEquals(
            driver.findElement(By.cssSelector(
                "[data-testid='search']")).getAttribute("value"),
            ""
        );

        // Step 10: Verify team dropdown is set to all
        Select resetTeam = new Select(
            driver.findElement(
                By.cssSelector("[data-testid='team']")
            )
        );

        Assert.assertEquals(
            resetTeam.getFirstSelectedOption().getAttribute("value"),
            "all"
        );

        System.out.println("Employee Names: " + actualNames);
        System.out.println("Result Count: " + actualCount);
        System.out.println("Search Field: Blank");
        System.out.println("Team Filter: All");
        System.out.println("Test 2 Passed Successfully!");
    }

    @AfterMethod
    public void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}