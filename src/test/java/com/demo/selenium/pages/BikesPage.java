package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class BikesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    private final By welcomeUser = By.id("welcome-user");
    private final By logoutBtn = By.id("btn-logout");
    private final By codeInput = By.id("code");
    private final By nameInput = By.id("name");
    private final By hourlyRateInput = By.id("hourlyRate");
    private final By batteryLevelInput = By.id("batteryLevel");
    private final By stationInput = By.id("station");
    private final By bikeIdInput = By.id("bike-id");
    private final By saveBtn = By.id("btn-save");
    private final By resetBtn = By.id("btn-reset");
    private final By searchInput = By.id("search-input");
    private final By searchBtn = By.id("btn-search");
    private final By bikeTable = By.id("bike-table");
    private final By errorMsg = By.id("error-msg");
    private final By successMsg = By.id("success-msg");

    public BikesPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public BikesPage waitUntilLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser));
        return this;
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText();
    }

    public boolean isOnBikesPage() {
        return driver.getCurrentUrl().contains("/bikes");
    }

    public LoginPage logout() {
        driver.findElement(logoutBtn).click();
        return new LoginPage(driver, baseUrl);
    }

    public BikesPage fillBikeForm(String code, String name, String hourlyRate, String battery, String station) {
        WebElement codeEl = wait.until(ExpectedConditions.visibilityOfElementLocated(codeInput));
        codeEl.clear();
        codeEl.sendKeys(code);

        WebElement nameEl = driver.findElement(nameInput);
        nameEl.clear();
        nameEl.sendKeys(name);

        WebElement rateEl = driver.findElement(hourlyRateInput);
        rateEl.clear();
        rateEl.sendKeys(hourlyRate);

        WebElement batEl = driver.findElement(batteryLevelInput);
        batEl.clear();
        batEl.sendKeys(battery);

        WebElement stEl = driver.findElement(stationInput);
        stEl.clear();
        stEl.sendKeys(station);
        return this;
    }

    public BikesPage clickSave() {
        driver.findElement(saveBtn).click();
        return this;
    }

    public BikesPage clickReset() {
        driver.findElement(resetBtn).click();
        return this;
    }

    public BikesPage search(String keyword) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        el.clear();
        el.sendKeys(keyword);
        driver.findElement(searchBtn).click();
        return this;
    }

    public BikesPage clickEdit(int bikeId) {
        By editBtn = By.id("btn-edit-" + bikeId);
        wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
        return this;
    }

    public BikesPage clickDelete(int bikeId) {
        By deleteBtn = By.id("btn-delete-" + bikeId);
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtn)).click();
        return this;
    }

    public String getBikeIdValue() {
        return driver.findElement(bikeIdInput).getAttribute("value");
    }

    public boolean isBikeCodeInTable(String code) {
        List<WebElement> rows = driver.findElements(By.cssSelector("#bike-table tbody tr"));
        for (WebElement row : rows) {
            if (code.equalsIgnoreCase(row.getAttribute("data-bike-code"))) {
                return true;
            }
        }
        return false;
    }

    public int getTableRowCount() {
        return driver.findElements(By.cssSelector("#bike-table tbody tr")).size();
    }

    public boolean isSuccessDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isErrorDisplayed() {
        try {
            return driver.findElement(errorMsg).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).getText();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText();
    }
}
