# Yêu cầu 3 — Xuất Test Report

## Cách chạy và lấy report

### 1. JUnit 5 (Unit Test)
```bash
mvn test -Pjunit
```
- Surefire reports: `target/surefire-reports/`
  - `*.txt`, `*.xml`, `TEST-*.xml`
  - Mở `target/surefire-reports/index.html` (nếu có) hoặc các file XML/TXT

### 2. TestNG (Servlet + Groups)
```bash
# Full suite theo testng.xml
mvn test -Ptestng

# Chỉ group smoke
mvn test -Ptestng -Dgroups=smoke
```
- Surefire / TestNG reports: `target/surefire-reports/`
  - `emailable-report.html`, `index.html` (TestNG default listeners)
- Thư mục phụ (nếu có): `test-output/`

### 3. Selenium E2E (UI + Screenshot + Extent)
```bash
# Cần Chrome/Chromium; app tự start Embedded Tomcat port 18080
mvn test -Pselenium
```
- Surefire: `target/surefire-reports/`
- **Screenshots**: thư mục `screenshots/` (mỗi TC quan trọng 1 file PNG)
- **Extent Report**: `reports/extent-report.html`
  - Gắn screenshot base64 vào từng test node

## Ghi chú dữ liệu test Selenium
- Username đăng ký / mã xe mới dùng timestamp (`u` + 6 số cuối millis, `BK-` + 6 số) để chạy lại nhiều lần không trùng dữ liệu trên RAM của `AppServer`.

## CI/CD (Yêu cầu 4)
Workflow GitHub Actions: `.github/workflows/ci.yml`
- Trigger: `push` / `pull_request` / `workflow_dispatch`
- Jobs: `junit`, `testng`, `testng-smoke`, `selenium`
- Upload Artifacts:
  - `junit-surefire-reports`
  - `testng-surefire-reports`
  - `testng-smoke-reports`
  - `selenium-reports-screenshots` (surefire + screenshots + extent)
