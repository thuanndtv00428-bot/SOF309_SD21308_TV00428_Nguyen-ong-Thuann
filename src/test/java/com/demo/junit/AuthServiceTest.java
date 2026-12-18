package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    // ========== LOGIN ==========

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công với admin hợp lệ")
    void login_success_admin() {
        User user = authService.login("admin", "Admin123");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("TC_JU_02: Đăng nhập thất bại - sai mật khẩu")
    void login_wrongPassword() {
        assertNull(authService.login("admin", "WrongPass1"));
    }

    @Test
    @DisplayName("TC_JU_03: Đăng nhập thất bại - username không tồn tại")
    void login_userNotFound() {
        assertNull(authService.login("unknown_user", "Admin123"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("TC_JU_04: Đăng nhập trả null khi username null/rỗng")
    void login_nullOrEmptyUsername(String username) {
        assertNull(authService.login(username, "Admin123"));
    }

    @Test
    @DisplayName("TC_JU_05: Đăng nhập ném IllegalStateException khi tài khoản bị khóa")
    void login_lockedAccount() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> authService.login("locked", "Locked123"));
        assertTrue(ex.getMessage().contains("khóa") || ex.getMessage().contains("Tài khoản"));
    }

    // ========== isValidPassword ==========

    @ParameterizedTest
    @CsvSource({
            "Admin123, true",
            "abc123, true",
            "A1bbbb, true",
            "123456, false",
            "abcdef, false",
            "abc 123, false",
            "abc12, false",
            "a1, false"
    })
    @DisplayName("TC_JU_06: isValidPassword - phân vùng hợp lệ/không hợp lệ")
    void isValidPassword_various(String password, boolean expected) {
        assertEquals(expected, authService.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_07: isValidPassword - null trả false")
    void isValidPassword_null() {
        assertFalse(authService.isValidPassword(null));
    }

    @Test
    @DisplayName("TC_JU_08: isValidPassword - biên độ dài 6 và 32")
    void isValidPassword_boundaryLength() {
        assertTrue(authService.isValidPassword("abcde1"));           // 6
        assertTrue(authService.isValidPassword("a" + "1".repeat(31))); // 32
        assertFalse(authService.isValidPassword("abcd1"));            // 5
        assertFalse(authService.isValidPassword("a" + "1".repeat(32))); // 33
    }

    // ========== REGISTER ==========

    @Test
    @DisplayName("TC_JU_09: Đăng ký thành công với dữ liệu hợp lệ")
    void register_success() {
        User user = authService.register("newuser01", "newuser01@evbike.vn", "Pass123", "Pass123");
        assertNotNull(user);
        assertEquals("newuser01", user.getUsername());
        assertEquals("USER", user.getRole());
        assertTrue(user.isActive());
        assertTrue(user.getId() > 0);
    }

    @Test
    @DisplayName("TC_JU_10: Đăng ký thất bại - username trùng")
    void register_duplicateUsername() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("admin", "other@evbike.vn", "Pass123", "Pass123"));
    }

    @Test
    @DisplayName("TC_JU_11: Đăng ký thất bại - email trùng")
    void register_duplicateEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("uniqueuser", "admin@evbike.vn", "Pass123", "Pass123"));
    }

    @Test
    @DisplayName("TC_JU_12: Đăng ký thất bại - confirmPassword không khớp")
    void register_passwordMismatch() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("userxyz", "userxyz@evbike.vn", "Pass123", "Pass456"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ab", "a", "user@name", "user name", "thisusernameistoolong123"})
    @DisplayName("TC_JU_13: Đăng ký thất bại - username sai format")
    void register_invalidUsername(String username) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register(username, "ok@evbike.vn", "Pass123", "Pass123"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "a@b", "@evbike.vn", "user@"})
    @DisplayName("TC_JU_14: Đăng ký thất bại - email sai format")
    void register_invalidEmail(String email) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("validuser", email, "Pass123", "Pass123"));
    }
}
