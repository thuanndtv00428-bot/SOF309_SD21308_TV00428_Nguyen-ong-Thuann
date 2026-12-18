package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium - Register Flow")
class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_04: Đăng ký thành công với username unique")
    void registerSuccess() {
        String suffix = String.valueOf(System.currentTimeMillis() % 1_000_000);
        String username = "u" + suffix;
        String email = username + "@evbike.vn";

        RegisterPage registerPage = new RegisterPage(driver, BASE_URL).open();
        LoginPage loginPage = registerPage.register(username, email, "Pass123", "Pass123");

        takeScreenshot("TC_SE_04_register_success");

        // Should redirect to /login?registered=true
        assertTrue(loginPage.isOnLoginPage() || driver.getCurrentUrl().contains("registered=true")
                || driver.getCurrentUrl().contains("/login"));
    }

    @Test
    @DisplayName("TC_SE_05: Đăng ký thất bại - username trùng")
    void registerDuplicateUsername() {
        RegisterPage registerPage = new RegisterPage(driver, BASE_URL).open();
        registerPage.enterUsername("admin")
                .enterEmail("unique_" + System.currentTimeMillis() + "@evbike.vn")
                .enterPassword("Pass123")
                .enterConfirmPassword("Pass123")
                .clickRegister();

        takeScreenshot("TC_SE_05_register_duplicate");

        assertTrue(registerPage.isOnRegisterPage() || registerPage.isErrorDisplayed());
        assertTrue(registerPage.isErrorDisplayed());
        assertTrue(registerPage.getErrorMessage().toLowerCase().contains("tồn tại")
                || registerPage.getErrorMessage().toLowerCase().contains("đã"));
    }

    @Test
    @DisplayName("TC_SE_06: Đăng ký thất bại - confirm password không khớp")
    void registerPasswordMismatch() {
        String suffix = String.valueOf(System.currentTimeMillis() % 1_000_000);
        RegisterPage registerPage = new RegisterPage(driver, BASE_URL).open();
        registerPage.enterUsername("u" + suffix)
                .enterEmail("u" + suffix + "@evbike.vn")
                .enterPassword("Pass123")
                .enterConfirmPassword("Pass456")
                .clickRegister();

        takeScreenshot("TC_SE_06_register_mismatch");

        assertTrue(registerPage.isErrorDisplayed());
        assertTrue(registerPage.getErrorMessage().toLowerCase().contains("khớp")
                || registerPage.getErrorMessage().toLowerCase().contains("xác nhận"));
    }
}
