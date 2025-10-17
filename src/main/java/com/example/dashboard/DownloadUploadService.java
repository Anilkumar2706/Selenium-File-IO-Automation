package com.example.dashboard;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.*;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class DownloadUploadService {

    private Consumer<String> listener = System.out::println;
    public void setListener(Consumer<String> l) { this.listener = l; }
    private void log(String s){ if (listener != null) listener.accept(s); }

    public void execute(String downloadPageUrl, String uploadPageUrl, Path downloadDir) throws Exception {
        Files.createDirectories(downloadDir);

        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir.toFile().getAbsolutePath());
        prefs.put("download.prompt_for_download", false);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--start-maximized");

        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        try {
            // 1) Go to download page and download first file
            driver.get(downloadPageUrl);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#content a[href*='download/']")));
            WebElement firstFile = driver.findElements(By.cssSelector("#content a[href*='download/']")).get(0);
            String fileName = firstFile.getText().trim();
            if (fileName.isEmpty()) fileName = "sample.txt";
            Path targetFile = downloadDir.resolve(fileName);
            Files.deleteIfExists(targetFile);
            log("Downloading: " + fileName);
            firstFile.click();
            waitForDownload(downloadDir, fileName, 45);
            log("✅ Downloaded: " + fileName);

            // 2) Upload the same file to the upload page
            driver.get(uploadPageUrl);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("file-upload")));
            driver.findElement(By.id("file-upload")).sendKeys(targetFile.toFile().getAbsolutePath());
            driver.findElement(By.id("file-submit")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h3")));
            log("✅ Upload successful!");
        } finally {
            driver.quit();
        }
    }

    private void waitForDownload(Path dir, String fileName, int timeoutSeconds) throws Exception {
        Path partial = dir.resolve(fileName + ".crdownload");
        Path target = dir.resolve(fileName);
        int waited = 0;
        while (waited < timeoutSeconds) {
            boolean done = Files.exists(target) && !Files.exists(partial);
            if (done) return;
            Thread.sleep(1000);
            waited++;
        }
        boolean any = Files.list(dir).anyMatch(p -> !p.getFileName().toString().endsWith(".crdownload"));
        if (any) return;
        throw new RuntimeException("Timed out waiting for download: " + fileName);
    }
}
