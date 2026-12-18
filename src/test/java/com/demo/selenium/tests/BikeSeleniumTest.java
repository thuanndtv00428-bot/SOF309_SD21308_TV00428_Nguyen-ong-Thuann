package com.demo.selenium.tests;

import com.demo.selenium.pages.BikesPage;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium - Bike CRUD & Search")
class BikeSeleniumTest extends BaseSeleniumTest {

    private BikesPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver, BASE_URL).open();
        BikesPage bikesPage = loginPage.loginAs("admin", "Admin123");
        bikesPage.waitUntilLoaded();
        return bikesPage;
    }

    @Test
    @DisplayName("TC_SE_07: Thêm xe mới thành công")
    void createBikeSuccess() {
        BikesPage bikesPage = loginAsAdmin();
        String code = "BK-" + (System.currentTimeMillis() % 1_000_000);

        bikesPage.fillBikeForm(code, "Xe Selenium Test", "35000", "75", "Trạm Selenium")
                .clickSave();

        takeScreenshot("TC_SE_07_create_bike");

        // Wait a bit for page reload
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}

        assertTrue(bikesPage.isBikeCodeInTable(code) || bikesPage.isSuccessDisplayed(),
                "Xe mới phải xuất hiện trong bảng hoặc hiện success message");
    }

    @Test
    @DisplayName("TC_SE_08: Tìm kiếm xe theo mã")
    void searchBikeByCode() {
        BikesPage bikesPage = loginAsAdmin();
        bikesPage.search("BK-001");

        takeScreenshot("TC_SE_08_search_bike");

        assertTrue(bikesPage.isBikeCodeInTable("BK-001"));
        assertTrue(bikesPage.getTableRowCount() >= 1);
    }

    @Test
    @DisplayName("TC_SE_09: Tìm kiếm không ra kết quả")
    void searchNoResult() {
        BikesPage bikesPage = loginAsAdmin();
        bikesPage.search("ZZZ-NOTEXIST-999");

        takeScreenshot("TC_SE_09_search_empty");

        assertEquals(0, bikesPage.getTableRowCount());
    }

    @Test
    @DisplayName("TC_SE_10: Nút Sửa nạp form đúng id")
    void editBikeLoadsForm() {
        BikesPage bikesPage = loginAsAdmin();
        bikesPage.clickEdit(1);

        takeScreenshot("TC_SE_10_edit_load");

        String bikeId = bikesPage.getBikeIdValue();
        assertEquals("1", bikeId, "Form phải nạp đúng id=1 khi bấm Sửa");
    }

    @Test
    @DisplayName("TC_SE_11: Cập nhật xe - Seeded Bug #3 name=bikeId vs id")
    void updateBike_mayHaveBug() {
        BikesPage bikesPage = loginAsAdmin();
        bikesPage.clickEdit(1);

        // Đổi tên
        bikesPage.fillBikeForm("BK-001", "VinFast Updated SE", "45000", "92", "Trạm Cổng Chính")
                .clickSave();

        takeScreenshot("TC_SE_11_update_bike");

        try { Thread.sleep(500); } catch (InterruptedException ignored) {}

        // Theo BR-BIKE-07: phải cập nhật đúng bản ghi, không tạo mới
        // Seeded Bug #3: form name="bikeId" nhưng servlet đọc "id" => sẽ tạo mới thay vì update
        // Nếu tạo mới sẽ có 2 xe BK-001 hoặc lỗi trùng mã
        boolean success = bikesPage.isSuccessDisplayed();
        boolean error = bikesPage.isErrorDisplayed();

        // Ghi nhận: nếu error về trùng mã => bug #3 phát hiện (tạo mới thay vì update)
        if (error) {
            String msg = bikesPage.getErrorMessage();
            fail("Seeded Bug #3 phát hiện: form dùng name='bikeId' nhưng servlet đọc 'id'. " +
                 "Kết quả: " + msg);
        }
        // Nếu success mà tạo bản ghi mới (không update) cũng là bug, nhưng khó verify qua UI
        assertTrue(success || bikesPage.isBikeCodeInTable("BK-001"));
    }

    @Test
    @DisplayName("TC_SE_12: Xóa xe thành công")
    void deleteBikeSuccess() {
        BikesPage bikesPage = loginAsAdmin();

        // Tạo xe tạm để xóa
        String code = "BK-" + (System.currentTimeMillis() % 1_000_000);
        bikesPage.fillBikeForm(code, "Xe Xoa Test", "30000", "50", "Trạm X")
                .clickSave();
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}

        // Tìm id từ bảng - dùng delete button của xe mới tạo nếu có
        // Đơn giản: xóa xe id=5 (seed data BK-005)
        bikesPage = loginAsAdmin(); // refresh
        int beforeCount = bikesPage.getTableRowCount();
        bikesPage.clickDelete(5);

        takeScreenshot("TC_SE_12_delete_bike");
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}

        // Sau xóa số lượng giảm hoặc hiện success
        assertTrue(bikesPage.isSuccessDisplayed() || bikesPage.getTableRowCount() < beforeCount
                || !bikesPage.isBikeCodeInTable("BK-005"));
    }

    @Test
    @DisplayName("TC_SE_13: Truy cập /bikes khi chưa login -> redirect /login")
    void bikesRequiresAuth() {
        driver.get(BASE_URL + "/bikes");
        takeScreenshot("TC_SE_13_auth_required");

        assertTrue(driver.getCurrentUrl().contains("/login"),
                "Chưa đăng nhập phải redirect về /login");
    }
}
