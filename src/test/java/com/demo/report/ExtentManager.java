package com.demo.report;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Singleton ExtentReports manager — xuất HTML report cho Selenium / TestNG.
 * File output: reports/extent-report.html
 */
public final class ExtentManager {

    private static ExtentReports extent;

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            try {
                Path dir = Paths.get("reports");
                Files.createDirectories(dir);
                String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                String path = dir.resolve("extent-report.html").toString();

                ExtentSparkReporter spark = new ExtentSparkReporter(path);
                spark.config().setDocumentTitle("EV Bike Mini — Test Report");
                spark.config().setReportName("SOF309 Automation Report");
                spark.config().setTheme(Theme.STANDARD);
                spark.config().setEncoding("UTF-8");

                extent = new ExtentReports();
                extent.attachReporter(spark);
                extent.setSystemInfo("Project", "EV Bike Mini (SOF309)");
                extent.setSystemInfo("Generated", stamp);
                extent.setSystemInfo("OS", System.getProperty("os.name"));
                extent.setSystemInfo("Java", System.getProperty("java.version"));
            } catch (Exception e) {
                throw new RuntimeException("Cannot init ExtentReports: " + e.getMessage(), e);
            }
        }
        return extent;
    }

    public static void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
