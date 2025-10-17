# Download + Upload Automation Dashboard (JavaFX + Selenium)

## What this does
- Opens Chrome
- Downloads a test file from a demo site
- Uploads the same file to a demo upload page
- Shows live logs in a desktop UI

## How to run
1. Open a terminal in this folder
2. Build:
   ```bash
   mvn -q clean package
   ```
3. Run the desktop app (either command works):
   ```bash
   mvn -q javafx:run
   # or
   mvn -q exec:java
   ```

## Notes
- You can change the URLs and pick a download folder directly in the app.
- ChromeDriver is auto-managed (no manual driver download needed).
