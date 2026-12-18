package com.demo.selenium.tests;

import com.demo.selenium.pages.BikesPage;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium - Login Flow")
class LoginSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01: Đăng nhập thành công với admin")
    void loginSuccess() {
        LoginPage loginPage = new LoginPage(driver, BASE_URL).open();
        BikesPage bikesPage = loginPage.loginAs("admin", "Admin123");
        bikesPage.waitUntilLoaded();

        takeScreenshot("TC_SE_01_login_success");

        assertTrue(bikesPage.isOnBikesPage());
        assertTrue(bikesPage.getWelcomeText().contains("admin"));
    }

    @Test
    @DisplayName("TC_SE_02: Đăng nhập thất bại - sai mật khẩu")
    void loginFailWrongPassword() {
        LoginPage loginPage = new LoginPage(driver, BASE_URL).open();
        loginPage.enterUsername("admin").enterPassword("WrongPass1").clickLogin();

        takeScreenshot("TC_SE_02_login_fail");

        assertTrue(loginPage.isOnLoginPage());
        assertTrue(loginPage.isErrorDisplayed());
        assertTrue(loginPage.getErrorMessage().toLowerCase().contains("không đúng")
                || loginPage.getErrorMessage().toLowerCase().contains("mật khẩu"));
    }

    @Test
    @DisplayName("TC_SE_03: Đăng nhập tài khoản bị khóa hiển thị lỗi")
    void loginLockedAccount() {
        LoginPage loginPage = new LoginPage(driver, BASE_URL).open();
        loginPage.enterUsername("locked").enterPassword("Locked123").clickLogin();

        takeScreenshot("TC_SE_03_login_locked");

        assertTrue(loginPage.isOnLoginPage());
        assertTrue(loginPage.isErrorDisplayed());
        assertTrue(loginPage.getErrorMessage().contains("khóa"));
    }
}
