package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.demo.AppServer;
import com.demo.report.ExtentManager;
import com.demo.repository.DataStore;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Base64;

/**
 * Base class cho Selenium E2E:
 * - Khởi động / tắt Embedded Tomcat
 * - Chrome headless
 * - Screenshot + gắn vào Extent Report
 */
public abstract class BaseSeleniumTest {

    protected static Tomcat tomcat;
    protected static final int PORT = 18080;
    protected static final String BASE_URL = "http://localhost:" + PORT;

    protected static ExtentReports extent;
    protected WebDriver driver;
    protected ExtentTest extentTest;

    @BeforeAll
    static void startServer() throws LifecycleException {
        DataStore.getInstance().reset();
        tomcat = AppServer.createAndStart(PORT);
        extent = ExtentManager.getInstance();
    }

    @AfterAll
    static void stopServer() throws LifecycleException {
        ExtentManager.flush();
        if (tomcat != null) {
            tomcat.stop();
            tomcat.destroy();
        }
    }

    @BeforeEach
    void setUpDriver(TestInfo testInfo) {
        DataStore.getInstance().reset();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1280,800");
        options.addArguments("--disable-gpu");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(15));

        String displayName = testInfo.getDisplayName();
        extentTest = extent.createTest(displayName);
        extentTest.assignCategory("Selenium");
    }

    @AfterEach
    void tearDownDriver(TestInfo testInfo) {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Chụp screenshot lưu file + gắn base64 vào Extent Report (nếu có).
     */
    protected void takeScreenshot(String name) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path destDir = Paths.get("screenshots");
            Files.createDirectories(destDir);
            Path dest = destDir.resolve(name + ".png");
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);

            if (extentTest != null) {
                byte[] bytes = Files.readAllBytes(dest);
                String base64 = Base64.getEncoder().encodeToString(bytes);
                extentTest.log(Status.INFO, "Screenshot: " + name,
                        MediaEntityBuilder.createScreenCaptureFromBase64String(base64, name).build());
            }
        } catch (IOException e) {
            System.err.println("Screenshot failed: " + e.getMessage());
            if (extentTest != null) {
                extentTest.warning("Screenshot failed: " + e.getMessage());
            }
        }
    }

    protected void logPass(String message) {
        if (extentTest != null) {
            extentTest.pass(message);
        }
    }

    protected void logFail(String message) {
        if (extentTest != null) {
            extentTest.fail(message);
        }
    }
}
