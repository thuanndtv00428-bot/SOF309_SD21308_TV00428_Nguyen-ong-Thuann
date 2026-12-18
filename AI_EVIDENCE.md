# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu:** Kiểm thử tự động đầy đủ 3 tầng (Service / Servlet / UI) theo đặc tả `BUSINESS_RULES.md`.
- **Phạm vi kiểm thử:** `AuthService`, `BikeService`, `TripFeeService` (JUnit 5); `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BikeServlet` (TestNG + Mockito); Luồng E2E `login.jsp`, `register.jsp`, `bikes.jsp` (Selenium POM).
- **Công cụ:** JUnit 5, TestNG, Mockito, Selenium WebDriver 4, ExtentReports 5, Maven Surefire, GitHub Actions.
- **Chiến lược dữ liệu test:** Phân vùng tương đương + giá trị biên + negative; Selenium dùng timestamp cho username/mã xe để chạy lặp không trùng dữ liệu.
- **Môi trường:** Java 17, Maven 3.9+, Embedded Tomcat 10.1, Chrome Headless.
- **Tiêu chí Pass/Fail:** Khớp expected theo `BUSINESS_RULES.md`; Fail ghi nhận bug thật (không sửa `src/main`).
- **Tiêu chí hoàn thành:** ≥ 28 Test Case, report đầy đủ, CI chạy trên GitHub Actions.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case (Gen AI + RAG)
- **Prompt đã dùng:** Nạp toàn bộ `BUSINESS_RULES.md` làm ngữ cảnh, yêu cầu thiết kế TC theo phân vùng tương đương, biên, negative; chia rõ JUnit / TestNG / Selenium; tối thiểu 28 TC.
- **Kết quả AI & Hiệu chỉnh của sinh viên:** AI sinh bảng TC đầy đủ; sinh viên đối chiếu từng rule, bổ sung case biên password 6/32, phí CAMPUS25/GREEN15, và ghi nhận Seeded Bug #1 (GREEN15 check sai subtotal).

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:** Sinh unit test cho `AuthService`, `BikeService`, `TripFeeService` với `@ParameterizedTest`, `@BeforeEach` reset DataStore, assert exception.
- **Kết quả AI & Hiệu chỉnh của sinh viên:** Code chạy được; chỉnh assertion message và case GREEN15 theo BR thực tế (ghi Fail có chủ đích).

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:** Mock `HttpServletRequest/Response/Session/RequestDispatcher`; group `smoke`/`regression`; cấu hình `testng.xml`.
- **Kết quả AI & Hiệu chỉnh của sinh viên:** ≥ 3 TC smoke; profile Maven `-Ptestng -Dgroups=smoke` hoạt động.

### Giai đoạn 4: Sinh code Selenium POM + Screenshot / ExtentReport
- **Prompt đã dùng:** Page Object Model (`LoginPage`, `RegisterPage`, `BikesPage`); headless Chrome; screenshot mỗi TC; gắn Extent Report.
- **Kết quả AI & Hiệu chỉnh của sinh viên:** BaseSeleniumTest start Embedded Tomcat port 18080; screenshot lưu `screenshots/`; Extent Report `reports/extent-report.html`.

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD (YAML GitHub Actions)
- **Prompt đã dùng:** Sinh workflow YAML chạy JUnit / TestNG full / TestNG smoke / Selenium headless; upload artifact surefire + screenshots + extent.
- **Kết quả AI & Hiệu chỉnh của sinh viên:** File `.github/workflows/ci.yml` — jobs `junit`, `testng`, `testng-smoke`, `selenium`; artifact retention 14 ngày. Trên CI cài Chrome và chạy `--headless=new`.
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **Seeded Bug #1 — GREEN15:** `TripFeeService` kiểm tra điều kiện giảm trên *subtotal* thay vì *afterDuration* → TC_JU_36 Fail (expected 450000, actual 382500).
  2. (Các TC khác Pass theo đặc tả.)
