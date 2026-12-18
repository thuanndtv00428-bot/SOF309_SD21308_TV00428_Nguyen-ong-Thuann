package com.demo.junit;

import com.demo.model.Bike;
import com.demo.repository.DataStore;
import com.demo.service.BikeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BikeService Unit Tests")
class BikeServiceTest {

    private BikeService bikeService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        bikeService = new BikeService();
    }

    @Test
    @DisplayName("TC_JU_15: findAll trả về danh sách xe seed")
    void findAll_returnsSeedData() {
        List<Bike> bikes = bikeService.findAll();
        assertFalse(bikes.isEmpty());
        assertTrue(bikes.size() >= 5);
    }

    @Test
    @DisplayName("TC_JU_16: create xe thành công với dữ liệu hợp lệ")
    void create_success() {
        Bike bike = bikeService.create("BK-999", "Xe Test Mới", 50000, 80, "Trạm Test");
        assertNotNull(bike);
        assertTrue(bike.getId() > 0);
        assertEquals("BK-999", bike.getCode());
        assertEquals("Xe Test Mới", bike.getName());
        assertEquals(50000, bike.getHourlyRate());
        assertEquals(80, bike.getBatteryLevel());
        assertEquals("Trạm Test", bike.getStation());
    }

    @Test
    @DisplayName("TC_JU_17: create chuẩn hóa code thành chữ hoa")
    void create_normalizesCodeToUpperCase() {
        Bike bike = bikeService.create("bk-abc", "Xe Thuong", 30000, 50, "Tram A");
        assertEquals("BK-ABC", bike.getCode());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"AB", "A", "INVALID CODE!", "THIS-CODE-IS-TOO-LONG"})
    @DisplayName("TC_JU_18: create thất bại - mã xe không hợp lệ")
    void create_invalidCode(String code) {
        assertThrows(IllegalArgumentException.class,
                () -> bikeService.create(code, "Xe Valid", 30000, 50, "Trạm Valid"));
    }

    @Test
    @DisplayName("TC_JU_19: create thất bại - mã xe trùng")
    void create_duplicateCode() {
        assertThrows(IllegalArgumentException.class,
                () -> bikeService.create("BK-001", "Xe Khac", 30000, 50, "Trạm Valid"));
    }

    @ParameterizedTest
    @CsvSource({
            "1, false",
            "0, false",
            "2, true",
            "100, true",
            "101, false"
    })
    @DisplayName("TC_JU_20: validate name - biên độ dài 2-100")
    void create_nameBoundary(String nameLenStr, boolean shouldPass) {
        int len = Integer.parseInt(nameLenStr);
        String name = "X".repeat(Math.max(len, 1));
        if (shouldPass) {
            assertDoesNotThrow(() -> bikeService.create("BK-NM" + len, name, 30000, 50, "Trạm OK"));
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> bikeService.create("BK-NM" + len, name, 30000, 50, "Trạm OK"));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "0, false",
            "-1, false",
            "1, true",
            "5000000, true",
            "5000001, false"
    })
    @DisplayName("TC_JU_21: validate hourlyRate - biên >0 và <=5_000_000")
    void create_hourlyRateBoundary(double rate, boolean shouldPass) {
        if (shouldPass) {
            assertDoesNotThrow(() -> bikeService.create("BK-HR" + (int) rate, "Xe Rate", rate, 50, "Trạm OK"));
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> bikeService.create("BK-HR" + (int) Math.abs(rate), "Xe Rate", rate, 50, "Trạm OK"));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "-1, false",
            "0, true",
            "100, true",
            "101, false"
    })
    @DisplayName("TC_JU_22: validate batteryLevel - biên 0-100")
    void create_batteryBoundary(int battery, boolean shouldPass) {
        if (shouldPass) {
            assertDoesNotThrow(() -> bikeService.create("BK-BT" + battery, "Xe Pin", 30000, battery, "Trạm OK"));
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> bikeService.create("BK-BT" + Math.abs(battery), "Xe Pin", 30000, battery, "Trạm OK"));
        }
    }

    @Test
    @DisplayName("TC_JU_23: search với keyword null/rỗng trả toàn bộ")
    void search_emptyKeywordReturnsAll() {
        List<Bike> all = bikeService.findAll();
        assertEquals(all.size(), bikeService.search(null).size());
        assertEquals(all.size(), bikeService.search("").size());
        assertEquals(all.size(), bikeService.search("   ").size());
    }

    @Test
    @DisplayName("TC_JU_24: search theo code/name/station không phân biệt hoa thường")
    void search_byKeyword() {
        List<Bike> byCode = bikeService.search("bk-001");
        assertFalse(byCode.isEmpty());
        assertTrue(byCode.stream().anyMatch(b -> b.getCode().equalsIgnoreCase("BK-001")));

        List<Bike> byStation = bikeService.search("cổng chính");
        assertFalse(byStation.isEmpty());
    }

    @Test
    @DisplayName("TC_JU_25: update thành công")
    void update_success() {
        Bike updated = bikeService.update(1, "BK-001", "VinFast Updated", 46000, 90, "Trạm Mới");
        assertEquals("VinFast Updated", updated.getName());
        assertEquals(46000, updated.getHourlyRate());
        assertEquals(90, updated.getBatteryLevel());
        assertEquals("Trạm Mới", updated.getStation());
    }

    @Test
    @DisplayName("TC_JU_26: update thất bại - id không tồn tại")
    void update_notFound() {
        assertThrows(IllegalArgumentException.class,
                () -> bikeService.update(9999, "BK-999", "Name", 30000, 50, "Station"));
    }

    @Test
    @DisplayName("TC_JU_27: delete thành công và delete id không tồn tại ném exception")
    void delete_successAndNotFound() {
        Bike created = bikeService.create("BK-DEL", "Xe Xoa", 30000, 50, "Trạm X");
        assertDoesNotThrow(() -> bikeService.delete(created.getId()));
        assertThrows(IllegalArgumentException.class, () -> bikeService.delete(created.getId()));
        assertThrows(IllegalArgumentException.class, () -> bikeService.delete(99999));
    }
}
