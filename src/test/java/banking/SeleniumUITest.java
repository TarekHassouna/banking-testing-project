package banking;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.nio.file.Paths;
import static org.junit.jupiter.api.Assertions.*;

@Tag("ui")
public class SeleniumUITest {
    private WebDriver driver;

    private String uiUrl(String fileName) {
        return Paths.get("ui", fileName).toAbsolutePath().toUri().toString();
    }

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void testLoginValidationErrors() {
        driver.get(uiUrl("login.html"));
        driver.findElement(By.id("loginBtn")).click();
        assertEquals("Client ID cannot be blank.", driver.findElement(By.id("errorLabel")).getText());

        driver.findElement(By.id("clientId")).sendKeys("INVALID");
        driver.findElement(By.id("loginBtn")).click();
        assertEquals("Invalid format. Expected format: ACC-XXXX.", driver.findElement(By.id("errorLabel")).getText());

        driver.findElement(By.id("clientId")).clear();
        driver.findElement(By.id("clientId")).sendKeys("ACC-1001");
        driver.findElement(By.id("password")).sendKeys("123");
        driver.findElement(By.id("loginBtn")).click();
        assertEquals("Password must be at least 4 characters long.", driver.findElement(By.id("errorLabel")).getText());

        driver.findElement(By.id("password")).clear();
        driver.findElement(By.id("password")).sendKeys("123456789");
        driver.findElement(By.id("loginBtn")).click();
        assertEquals("Password cannot exceed 8 characters.", driver.findElement(By.id("errorLabel")).getText());

        driver.findElement(By.id("password")).clear();
        driver.findElement(By.id("password")).sendKeys("ab@12");
        driver.findElement(By.id("loginBtn")).click();
        assertEquals("Password must contain alphanumeric characters only.", driver.findElement(By.id("errorLabel")).getText());

        driver.findElement(By.id("password")).clear();
        driver.findElement(By.id("password")).sendKeys("pass1234");
        driver.findElement(By.id("loginBtn")).click();
        assertEquals("Please select a user role.", driver.findElement(By.id("errorLabel")).getText());
    }

    @Test
    void testLoginClientRoutesToDashboardAndDepositWorks() {
        driver.get(uiUrl("login.html"));
        driver.findElement(By.id("clientId")).sendKeys("ACC-1001");
        driver.findElement(By.id("password")).sendKeys("pass1234");
        driver.findElement(By.id("roleClient")).click();
        driver.findElement(By.id("loginBtn")).click();

        assertTrue(driver.getCurrentUrl().endsWith("dashboard.html"));
        assertEquals("Verified", driver.findElement(By.id("statusLabel")).getText());
        assertTrue(driver.findElement(By.id("depositBtn")).isEnabled());
        assertTrue(driver.findElement(By.id("withdrawBtn")).isEnabled());
        assertTrue(driver.findElement(By.id("transferBtn")).isEnabled());

        driver.findElement(By.id("amountInput")).sendKeys("-50");
        driver.findElement(By.id("depositBtn")).click();
        assertFalse(driver.findElement(By.id("inputError")).getText().isEmpty());

        driver.findElement(By.id("amountInput")).clear();
        driver.findElement(By.id("amountInput")).sendKeys("100");
        driver.findElement(By.id("depositBtn")).click();
        assertEquals("Deposit successful", driver.findElement(By.id("notificationBox")).getText());
    }

    @Test
    void testSuspendedAndClosedDashboardStates() {
        driver.get(uiUrl("login.html"));
        driver.findElement(By.id("clientId")).sendKeys("ACC-1002");
        driver.findElement(By.id("password")).sendKeys("pass1234");
        driver.findElement(By.id("roleClient")).click();
        driver.findElement(By.id("loginBtn")).click();

        assertEquals("Suspended", driver.findElement(By.id("statusLabel")).getText());
        assertFalse(driver.findElement(By.id("withdrawBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("transferBtn")).isEnabled());

        driver.get(uiUrl("login.html"));
        driver.findElement(By.id("clientId")).sendKeys("ACC-1003");
        driver.findElement(By.id("password")).sendKeys("pass1234");
        driver.findElement(By.id("roleClient")).click();
        driver.findElement(By.id("loginBtn")).click();

        assertEquals("Closed", driver.findElement(By.id("statusLabel")).getText());
        assertFalse(driver.findElement(By.id("depositBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("withdrawBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("transferBtn")).isEnabled());
    }

    @Test
    void testAdminWorkflowUpdatesState() {
        driver.get(uiUrl("login.html"));
        driver.findElement(By.id("clientId")).sendKeys("ACC-9000");
        driver.findElement(By.id("password")).sendKeys("admin123");
        driver.findElement(By.id("roleAdmin")).click();
        driver.findElement(By.id("loginBtn")).click();

        assertTrue(driver.getCurrentUrl().endsWith("admin.html"));
        driver.findElement(By.cssSelector("[data-action='Violation'][data-acc='ACC-1001']")).click();
        assertEquals("Suspended", driver.findElement(By.cssSelector("[data-status='ACC-1001']")).getText());
        assertFalse(driver.findElement(By.id("auditLog")).getText().isEmpty());
    }
}
