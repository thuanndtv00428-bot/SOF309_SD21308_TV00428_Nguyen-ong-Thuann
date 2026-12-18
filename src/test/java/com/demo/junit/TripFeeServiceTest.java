package com.demo.junit;

import com.demo.repository.DataStore;
import com.demo.service.TripFeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TripFeeService Unit Tests")
class TripFeeServiceTest {

    private TripFeeService tripFeeService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        tripFeeService = new TripFeeService();
    }

    @Test
    @DisplayName("TC_JU_28: Tính phí cơ bản 1-3 giờ - không giảm thời lượng")
    void calculateFee_noDurationDiscount() {
        // 50000 * 2 = 100000, discount 0%
        double fee = tripFeeService.calculateFee(50000, 2, null);
        assertEquals(100000, fee);
    }

    @Test
    @DisplayName("TC_JU_29: Tính phí 4-7 giờ - giảm 10%")
    void calculateFee_10PercentDurationDiscount() {
        // 50000 * 5 = 250000, after 10% = 225000
        double fee = tripFeeService.calculateFee(50000, 5, null);
        assertEquals(225000, fee);
    }

    @Test
    @DisplayName("TC_JU_30: Tính phí >=8 giờ - giảm 15%")
    void calculateFee_15PercentDurationDiscount() {
        // 50000 * 10 = 500000, after 15% = 425000
        double fee = tripFeeService.calculateFee(50000, 10, null);
        assertEquals(425000, fee);
    }

    @Test
    @DisplayName("TC_JU_31: hourlyRate <= 0 ném IllegalArgumentException")
    void calculateFee_invalidHourlyRate() {
        assertThrows(IllegalArgumentException.class, () -> tripFeeService.calculateFee(0, 2, null));
        assertThrows(IllegalArgumentException.class, () -> tripFeeService.calculateFee(-100, 2, null));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 73, 100})
    @DisplayName("TC_JU_32: hours ngoài [1,72] ném exception")
    void calculateFee_invalidHours(int hours) {
        assertThrows(IllegalArgumentException.class,
                () -> tripFeeService.calculateFee(50000, hours, null));
    }

    @Test
    @DisplayName("TC_JU_33: Biên hours = 1 và hours = 72 hợp lệ")
    void calculateFee_hoursBoundary() {
        assertDoesNotThrow(() -> tripFeeService.calculateFee(10000, 1, null));
        assertDoesNotThrow(() -> tripFeeService.calculateFee(10000, 72, null));
    }

    @Test
    @DisplayName("TC_JU_34: CAMPUS25 giảm 25% trên afterDuration, max 600000")
    void calculateFee_campus25() {
        // 100000 * 5 = 500000, after 10% = 450000
        // CAMPUS25: 25% of 450000 = 112500
        // total = 450000 - 112500 = 337500
        double fee = tripFeeService.calculateFee(100000, 5, "CAMPUS25");
        assertEquals(337500, fee);
    }

    @Test
    @DisplayName("TC_JU_35: CAMPUS25 áp dụng max discount 600000")
    void calculateFee_campus25_maxCap() {
        // 200000 * 10 = 2000000, after 15% = 1700000
        // 25% of 1700000 = 425000 < 600000
        // total = 1700000 - 425000 = 1275000
        double fee = tripFeeService.calculateFee(200000, 10, "campus25");
        assertEquals(1275000, fee);
    }

    @Test
    @DisplayName("TC_JU_36: GREEN15 - theo BUSINESS_RULES kiểm tra afterDuration >= 500000")
    void calculateFee_green15_shouldCheckAfterDuration() {
        // Theo BR-FEE-03: GREEN15 chỉ áp dụng khi afterDuration >= 500_000
        // Case: hourlyRate=100000, hours=5
        // subtotal = 500000, afterDuration (10%) = 450000 < 500000
        // => KHÔNG được giảm GREEN15 theo spec
        // Nhưng code seed bug kiểm tra subtotal (>=500000) nên sẽ giảm
        // Expected theo BUSINESS_RULES: 450000 (không giảm pass)
        double fee = tripFeeService.calculateFee(100000, 5, "GREEN15");
        // Ghi nhận: nếu code đúng BR thì fee=450000; nếu bug thì fee = 450000 - min(450000*0.15, 300000) = 382500
        // Test theo BUSINESS_RULES.md (chân lý)
        assertEquals(450000, fee,
                "GREEN15 phải kiểm tra afterDuration >= 500000 theo BR-FEE-03. " +
                "Nếu Fail: phát hiện Seeded Bug #1 (code kiểm tra subtotal thay vì afterDuration)");
    }

    @Test
    @DisplayName("TC_JU_37: GREEN15 áp dụng đúng khi afterDuration >= 500000")
    void calculateFee_green15_valid() {
        // 100000 * 8 = 800000, after 15% = 680000 >= 500000
        // GREEN15: 15% of 680000 = 102000 < 300000
        // total = 680000 - 102000 = 578000
        double fee = tripFeeService.calculateFee(100000, 8, "GREEN15");
        assertEquals(578000, fee);
    }

    @Test
    @DisplayName("TC_JU_38: Mã ưu đãi không hợp lệ ném exception")
    void calculateFee_invalidPassCode() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> tripFeeService.calculateFee(50000, 2, "INVALID"));
        assertTrue(ex.getMessage().contains("không hợp lệ"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("TC_JU_39: passCode null/rỗng không giảm thêm")
    void calculateFee_emptyPassCode(String passCode) {
        double fee = tripFeeService.calculateFee(50000, 2, passCode);
        assertEquals(100000, fee);
    }
}
