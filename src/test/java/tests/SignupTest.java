package tests;

import driver.DriverFactory;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.MailTmService;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

public class SignupTest {

    private WebDriver driver;
    private JavascriptExecutor js;
    private WebDriverWait wait;
    private MailTmService mailService;

    private static final String BASE_URL = "https://authorized-partner.vercel.app/";

    @BeforeMethod
    public void setUp() {
        driver = DriverFactory.createDriver();
        js = (JavascriptExecutor) driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        mailService = new MailTmService();
    }

    @AfterMethod
    public void tearDown() {
        if (mailService != null) mailService.deleteAccount();
        if (driver != null) driver.quit();
    }

    // Helpers

    private void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    private void type(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        wait.until(ExpectedConditions.elementToBeClickable(el));
        try {
            el.clear();
            el.sendKeys(text);
        } catch (Exception e) {
            js.executeScript("arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input', {bubbles:true}));", el, text);
        }
    }

    private void checkAllCheckboxes() {
        driver.findElements(By.xpath("//button[@role='checkbox']"))
              .forEach(cb -> js.executeScript("arguments[0].click();", cb));
    }

    private void uploadFiles() {
        List<WebElement> inputs = driver.findElements(By.xpath("//input[@type='file']"));
        for (int i = 0; i < inputs.size(); i++) {
            try {
                String path = System.getProperty("java.io.tmpdir") + "signup_doc_" + i + ".txt";
                Files.write(Paths.get(path), ("Document " + i).getBytes());
                inputs.get(i).sendKeys(path);
            } catch (Exception e) {
                System.err.println("Upload failed: " + e.getMessage());
            }
        }
    }

    private void selectPreferredCountry(String country) {
    	
        click(By.xpath("//button[contains(.,'Select Your Preferred Countries')]"));
        
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@placeholder='Search...']")));
        type(By.xpath("//input[@placeholder='Search...']"), country);
        
        wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//span[contains(.,'" + country + "')]/ancestor::div[contains(@class,'cursor-pointer')]")));
        click(By.xpath("//span[contains(.,'" + country + "')]/ancestor::div[contains(@class,'cursor-pointer')]"));
        try { driver.findElement(By.tagName("body")).click(); } catch (Exception e) {}
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    @Test
    @Description("Complete signup flow: Home -> Terms -> Setup -> OTP -> Agency Details -> Professional Experience -> Verification")
    public void testSuccessfulSignup() {
        openHomepage();
        clickJoinUsNow();
        acceptTerms();
        fillSetupForm();
        verifyOTP();
        fillAgencyDetails();
        fillProfessionalExperience();
        fillVerification();
        verifySuccess();
    }

    @Step("Open homepage")
    private void openHomepage() {
        driver.get(BASE_URL);
    }

    @Step("Click Join Us Now")
    private void clickJoinUsNow() {
        click(By.xpath("//button[contains(.,'Join Us Now')]"));
    }

    @Step("Accept terms")
    private void acceptTerms() {
        click(By.id("remember"));
        click(By.xpath("//button[contains(.,'Continue')]"));
    }

    @Step("Fill setup form")
    private void fillSetupForm() {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.name("firstName")));

        type(By.name("firstName"), "Saurav");
        type(By.name("lastName"), "Manandhar");

        String email = mailService.createTempAccount();
        Assert.assertNotNull(email, "Could not create temp email");
        type(By.name("email"), email);
        type(By.name("password"), "Secure@123");
        type(By.name("confirmPassword"), "Secure@123");
        type(By.name("phoneNumber"), "226241" + String.format("%04d", (int)(Math.random() * 10000)));
        sleep(2000); // Phone verification — no DOM element to wait for

        click(By.xpath("//button[@role='combobox']"));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@placeholder='Search...']")));
        type(By.xpath("//input[@placeholder='Search...']"), "Nepal");
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@role='option']")));
        click(By.xpath("//div[@role='option']"));
        try { driver.findElement(By.tagName("body")).click(); } catch (Exception e) {}

        click(By.xpath("//button[contains(.,'Next')]"));
    }

    @Step("Verify OTP")
    private void verifyOTP() {
        wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(.,'Verify Code')]")));

        String otp = mailService.getOTP(120);
        Assert.assertNotNull(otp, "OTP not received");

        type(By.cssSelector("input[data-input-otp='true']"), otp);
        click(By.xpath("//button[contains(.,'Verify Code')]"));
    }

    @Step("Fill agency details")
    private void fillAgencyDetails() {
        wait.until(d -> d.getCurrentUrl().contains("step=details"));

        type(By.name("agency_name"), "Test Agency Inc.");
        type(By.name("role_in_agency"), "Manager");
        type(By.name("agency_email"), "agency@testagency.com");
        type(By.name("agency_website"), "www.testagency.com");
        type(By.name("agency_address"), "123 Business Ave, Toronto, ON");

        click(By.xpath("//button[contains(.,'Select Your Region')]"));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@placeholder='Search...']")));
        type(By.xpath("//input[@placeholder='Search...']"), "Canada");
        wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//span[contains(.,'Canada')]/ancestor::div[contains(@class,'cursor-pointer')]")));
        click(By.xpath("//span[contains(.,'Canada')]/ancestor::div[contains(@class,'cursor-pointer')]"));
        try { driver.findElement(By.tagName("body")).click(); } catch (Exception e) {}

        click(By.xpath("//button[contains(.,'Next')]"));
    }

    @Step("Fill professional experience")
    private void fillProfessionalExperience() {
        wait.until(d -> d.getCurrentUrl().contains("step=professional-experience"));

        click(By.xpath("//button[contains(.,'Select Your Experience Level')]"));

        // Only match options that contain "year" — avoids stale country combobox options in DOM
        List<WebElement> opts = driver.findElements(By.xpath("//div[@role='option' and contains(.,'year')]"));
        if (opts.isEmpty()) {
            // fallback: just click any role=option visible now
            opts = driver.findElements(By.xpath("//div[@role='option']"));
        }
        for (WebElement o : opts) {
            o.click();
            break;
        }
        try { driver.findElement(By.tagName("body")).click(); } catch (Exception e) {}

        checkAllCheckboxes();

        type(By.name("number_of_students_recruited_annually"), "100");
        type(By.name("focus_area"), "Undergraduate admissions to Canada");
        type(By.name("success_metrics"), "95");

        click(By.xpath("//button[contains(.,'Next')]"));
    }

    @Step("Fill verification page")
    private void fillVerification() {
        WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(30));
        longWait.until(d -> d.getCurrentUrl().contains("step=verification"));

        type(By.name("business_registration_number"), "BRN-12345-2024");
        type(By.name("certification_details"), "ICEF Certified Education Agent, 5+ years");

        checkAllCheckboxes();
        uploadFiles();
        selectPreferredCountry("Canada");

        click(By.xpath("//button[contains(.,'Submit')]"));
    }

    @Step("Verify redirect to /admin")
    private void verifySuccess() {
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> d.getCurrentUrl().contains("/admin"));
    }

}
