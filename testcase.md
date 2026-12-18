# Danh sách Test Case — EV Bike Mini (SOF309)

> Thiết kế dựa trên `BUSINESS_RULES.md` (Single Source of Truth) — áp dụng phân vùng tương đương, giá trị biên, negative test.
> Kết quả Actual/Trạng thái ghi nhận sau khi chạy thực tế trên code `src/main/`.

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Ghi chú |
| :--- | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | **39** | AuthService + BikeService + TripFeeService |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | **15** (smoke: 6) | Servlet + Mockito |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | **13** | E2E UI + Screenshot |
| **Tổng cộng** | **≥ 28** | **67** | |

---

## 2. JUnit 5 Test Cases (`AuthService`, `BikeService`, `TripFeeService`)

| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập thành công admin | `username="admin", password="Admin123"` | Trả về `User` role=ADMIN, active=true | User admin ADMIN true | Pass |
| TC_JU_02 | Đăng nhập sai mật khẩu | `admin` / `WrongPass1` | `null` | null | Pass |
| TC_JU_03 | Username không tồn tại | `unknown_user` / `Admin123` | `null` | null | Pass |
| TC_JU_04 | Username null/rỗng/whitespace | null, "", "   " | `null` | null | Pass |
| TC_JU_05 | Tài khoản bị khóa | `locked` / `Locked123` | `IllegalStateException` khóa | IllegalStateException | Pass |
| TC_JU_06 | isValidPassword phân vùng | Admin123→true; 123456→false; abcdef→false; "abc 123"→false | Đúng theo BR-AUTH-02 | Đúng | Pass |
| TC_JU_07 | isValidPassword null | null | false | false | Pass |
| TC_JU_08 | isValidPassword biên độ dài 6/32 | len=6 true; len=32 true; len=5 false; len=33 false | Đúng biên | Đúng | Pass |
| TC_JU_09 | Đăng ký thành công | username/email/pass hợp lệ | User role=USER, active=true | Thành công | Pass |
| TC_JU_10 | Username trùng | username=`admin` | IllegalArgumentException | Exception | Pass |
| TC_JU_11 | Email trùng | email=`admin@evbike.vn` | IllegalArgumentException | Exception | Pass |
| TC_JU_12 | confirmPassword không khớp | Pass123 ≠ Pass456 | IllegalArgumentException | Exception | Pass |
| TC_JU_13 | Username sai format | ab, user@name, quá dài... | IllegalArgumentException | Exception | Pass |
| TC_JU_14 | Email sai format | invalid, a@b, @evbike.vn | IllegalArgumentException | Exception | Pass |
| TC_JU_15 | findAll trả seed data | — | ≥ 5 xe | ≥ 5 | Pass |
| TC_JU_16 | create xe hợp lệ | BK-999, tên, rate, pin, trạm | Bike mới, code chuẩn hóa | Thành công | Pass |
| TC_JU_17 | create chuẩn hóa code hoa | `bk-abc` | Code = `BK-ABC` | BK-ABC | Pass |
| TC_JU_18 | create mã xe invalid | null, "", AB, ký tự lạ, quá dài | IllegalArgumentException | Exception | Pass |
| TC_JU_19 | create mã xe trùng | BK-001 | IllegalArgumentException | Exception | Pass |
| TC_JU_20 | name biên 2–100 | len 0/1 fail; 2/100 pass; 101 fail | Đúng biên | Đúng | Pass |
| TC_JU_21 | hourlyRate biên | ≤0 fail; 1 pass; 5e6 pass; >5e6 fail | Đúng biên | Đúng | Pass |
| TC_JU_22 | batteryLevel biên | -1 fail; 0/100 pass; 101 fail | Đúng biên | Đúng | Pass |
| TC_JU_23 | search null/rỗng | null, "", "   " | Toàn bộ danh sách | Toàn bộ | Pass |
| TC_JU_24 | search keyword | "bk-001", "cổng chính" | Lọc đúng, ignore case | Đúng | Pass |
| TC_JU_25 | update thành công | id=1, đổi name/rate/pin/station | Cập nhật đúng | Đúng | Pass |
| TC_JU_26 | update id không tồn tại | id=9999 | IllegalArgumentException | Exception | Pass |
| TC_JU_27 | delete thành công / not found | id hợp lệ / id đã xóa / 99999 | Thành công / Exception | Đúng | Pass |
| TC_JU_28 | Phí 1–3h không giảm duration | rate=50k, h=2, no pass | 100000 | 100000 | Pass |
| TC_JU_29 | Phí 4–7h giảm 10% | rate=50k, h=5 | 225000 | 225000 | Pass |
| TC_JU_30 | Phí ≥8h giảm 15% | rate=50k, h=10 | 425000 | 425000 | Pass |
| TC_JU_31 | hourlyRate ≤0 | 0, -100 | IllegalArgumentException | Exception | Pass |
| TC_JU_32 | hours ngoài [1,72] | 0, -1, 73, 100 | IllegalArgumentException | Exception | Pass |
| TC_JU_33 | hours biên 1 và 72 | 1, 72 | Không exception | OK | Pass |
| TC_JU_34 | CAMPUS25 giảm 25% | rate=100k, h=5 | 337500 | 337500 | Pass |
| TC_JU_35 | CAMPUS25 max cap | rate=200k, h=10 | 1275000 | 1275000 | Pass |
| TC_JU_36 | GREEN15 check afterDuration (BR) | rate=100k, h=5 → afterDur=450k < 500k | **450000** (không giảm GREEN15) | **382500** (bug: check subtotal) | **Fail** (Seeded Bug #1) |
| TC_JU_37 | GREEN15 hợp lệ afterDur≥500k | rate=100k, h=8 → after=680k | 578000 | 578000 | Pass |
| TC_JU_38 | passCode invalid | "INVALID" | IllegalArgumentException | Exception | Pass |
| TC_JU_39 | passCode null/rỗng | null, "", "   " | Không giảm thêm | Không giảm | Pass |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BikeServlet`)

| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | smoke, regression | LoginServlet.doGet chưa login | session=null | Forward `/WEB-INF/views/login.jsp` | Forward login.jsp | Pass |
| TC_NG_02 | smoke, regression | LoginServlet.doGet đã login | session có currentUser | Redirect `/bikes` | Redirect /bikes | Pass |
| TC_NG_03 | smoke, regression | LoginServlet.doPost success | admin/Admin123 | Session set + redirect /bikes | OK | Pass |
| TC_NG_04 | regression | LoginServlet.doPost sai TT | user null | set error + forward login.jsp | OK | Pass |
| TC_NG_05 | regression | LoginServlet.doPost account locked | IllegalStateException | set error khóa + forward | OK | Pass |
| TC_NG_06 | regression | RegisterServlet.doGet | — | Forward register.jsp | OK | Pass |
| TC_NG_07 | smoke, regression | RegisterServlet.doPost success | register OK | Redirect `/login?registered=true` | OK | Pass |
| TC_NG_08 | regression | RegisterServlet.doPost fail | IllegalArgumentException | set error + forward register.jsp | OK | Pass |
| TC_NG_09 | smoke, regression | LogoutServlet.doGet có session | session ≠ null | invalidate + redirect /login | OK | Pass |
| TC_NG_10 | regression | LogoutServlet.doGet không session | session=null | redirect /login | OK | Pass |
| TC_NG_11 | smoke, regression | BikeServlet.doGet chưa login | session=null | Redirect /login, không gọi service | OK | Pass |
| TC_NG_12 | regression | BikeServlet.doGet đã login | có currentUser | set bikes + forward bikes.jsp | OK | Pass |
| TC_NG_13 | regression | BikeServlet.doGet có keyword | keyword=BK-001 | Gọi search, không findAll | OK | Pass |
| TC_NG_14 | regression | BikeServlet.doPost chưa login | session=null | **Redirect /login, không delete** (BR-BIKE-01) | **Không redirect, vẫn xử lý** | **Fail** (Seeded Bug #2) |
| TC_NG_15 | regression | BikeServlet.doPost delete đã login | action=delete, id=1 | delete + success + forward | OK | Pass |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `bikes.jsp`)

| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng nhập thành công | Mở /login → nhập admin/Admin123 → #btn-login | Redirect /bikes, hiện #welcome-user chứa admin | Redirect /bikes, welcome admin | Pass |
| TC_SE_02 | Đăng nhập sai MK | admin / WrongPass1 → submit | Ở /login, hiện #error-msg | error-msg hiện | Pass |
| TC_SE_03 | Đăng nhập account khóa | locked / Locked123 → submit | Ở /login, error chứa "khóa" | error chứa khóa | Pass |
| TC_SE_04 | Đăng ký thành công | /register → username unique + email + Pass123 → submit | Redirect /login?registered=true | Redirect login | Pass |
| TC_SE_05 | Đăng ký username trùng | username=admin → submit | Ở /register, #error-msg tồn tại | error tồn tại | Pass |
| TC_SE_06 | Đăng ký confirm sai | password ≠ confirm → submit | #error-msg khớp/xác nhận | error hiện | Pass |
| TC_SE_07 | Thêm xe mới | Login → điền form mã BK-{ts} → #btn-save | Xe xuất hiện trong bảng / success | Thành công | Pass |
| TC_SE_08 | Tìm kiếm theo mã | Login → search BK-001 → #btn-search | Bảng chứa BK-001 | Có BK-001 | Pass |
| TC_SE_09 | Tìm kiếm không kết quả | search ZZZ-NOTEXIST-999 | 0 dòng trong bảng | 0 dòng | Pass |
| TC_SE_10 | Nút Sửa nạp form | Click #btn-edit-1 | #bike-id value = "1" | value=1 | Pass |
| TC_SE_11 | Cập nhật xe (Bug #3) | Edit id=1 → đổi name → Save | Cập nhật đúng bản ghi (không tạo mới) | Có thể lỗi trùng mã do name=bikeId | **Fail** (Seeded Bug #3) nếu lỗi trùng |
| TC_SE_12 | Xóa xe | Login → #btn-delete-5 | Xe biến mất / success | Thành công | Pass |
| TC_SE_13 | /bikes yêu cầu auth | Mở /bikes khi chưa login | Redirect /login | Redirect /login | Pass |

---

## 5. Seeded Bugs phát hiện được (so với BUSINESS_RULES.md)

| # | Vị trí | Mô tả | BR bị vi phạm | Test Case phát hiện |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `TripFeeService.calculateFee` GREEN15 | Kiểm tra ngưỡng trên `subtotal` thay vì `afterDuration` | BR-FEE-03 | TC_JU_36 |
| 2 | `BikeServlet.doPost` | Thiếu kiểm tra `isAuthenticated` | BR-BIKE-01 | TC_NG_14 |
| 3 | `bikes.jsp` form | `name="bikeId"` trong khi servlet đọc `id` | BR-BIKE-07 | TC_SE_11 |

---

## 6. Cách chạy

```bash
# JUnit 5
mvn test -Pjunit

# TestNG (toàn bộ)
mvn test -Ptestng

# TestNG group smoke
mvn test -Ptestng -Dgroups=smoke

# Selenium (cần Chrome/ChromeDriver; AppServer tự start trên port 18080)
mvn test -Pselenium
```
