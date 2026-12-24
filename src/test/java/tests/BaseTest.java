package tests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Opens and closes Chrome for every test and holds the steps that several tests share. */
abstract class BaseTest {

    static final String URL = System.getProperty("app.url", "https://www.saucedemo.com/");
    /** standard_user = baseline build, problem_user = release candidate. */
    static final String USER = System.getProperty("app.user", "standard_user");
    /** Public demo password that the site prints on its own login page. */
    static final String PASSWORD = "secret_sauce";

    static final By TITLE = dataTest("title");
    static final By ERROR = dataTest("error");
    static final By CART_BADGE = dataTest("shopping-cart-badge");
    static final By ADD_BACKPACK = dataTest("add-to-cart-sauce-labs-backpack");
    static final By REMOVE_BACKPACK = dataTest("remove-sauce-labs-backpack");

    WebDriver driver;
    WebDriverWait wait;

    /** Saves a screenshot when a test fails, as evidence for the defect report. */
    @RegisterExtension
    AfterTestExecutionCallback screenshotOnFailure = context -> {
        if (context.getExecutionException().isPresent() && driver != null) {
            saveScreenshot(context.getRequiredTestMethod().getName());
        }
    };

    @BeforeEach
    void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        // Stops Chrome's "change your password" pop-up from covering the page.
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(URL);
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    static By dataTest(String value) {
        return By.cssSelector("[data-test='" + value + "']");
    }

    void login(String user, String password) {
        type(dataTest("username"), user);
        type(dataTest("password"), password);
        click(dataTest("login-button"));
    }

    void loginAsValidUser() {
        login(USER, PASSWORD);
        visible(ADD_BACKPACK);
    }

    WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    void type(By locator, String text) {
        WebElement field = visible(locator);
        field.clear();
        field.sendKeys(text);
    }

    /** Waits for a condition and returns false instead of throwing when it never happens. */
    boolean becomesTrue(ExpectedCondition<Boolean> condition) {
        try {
            return wait.until(condition);
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void saveScreenshot(String name) throws IOException {
        Path folder = Files.createDirectories(Path.of("target", "screenshots"));
        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Files.write(folder.resolve(name + "_" + USER + ".png"), png);
    }
}
