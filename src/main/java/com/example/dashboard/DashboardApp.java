package com.example.dashboard;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DashboardApp extends Application {

    private final TextArea log = new TextArea();
    private final TextField downloadUrl = new TextField("https://the-internet.herokuapp.com/download");
    private final TextField uploadUrl = new TextField("https://the-internet.herokuapp.com/upload");
    private final TextField downloadDir = new TextField(Paths.get("downloads").toAbsolutePath().toString());
    private final Button runBtn = new Button("Run Automation");
    private final Button chooseBtn = new Button("Choose Folder");
    private final ExecutorService pool = Executors.newSingleThreadExecutor();

    @Override
    public void start(Stage stage) {
        stage.setTitle("File Download + Upload Automation");

        var form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(12));

        int r = 0;
        form.add(new Label("Download page URL:"), 0, r);
        form.add(downloadUrl, 1, r++);
        form.add(new Label("Upload page URL:"), 0, r);
        form.add(uploadUrl, 1, r++);

        HBox dirBox = new HBox(8, downloadDir, chooseBtn);
        dirBox.setAlignment(Pos.CENTER_LEFT);
        form.add(new Label("Download folder:"), 0, r);
        form.add(dirBox, 1, r++);

        runBtn.setMaxWidth(Double.MAX_VALUE);
        var runBox = new HBox(runBtn);
        runBox.setAlignment(Pos.CENTER_RIGHT);
        runBox.setPadding(new Insets(0,12,12,12));

        log.setEditable(false);
        log.setWrapText(true);
        log.setPrefRowCount(16);

        chooseBtn.setOnAction(e -> {
            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setTitle("Choose download folder");
            File f = chooser.showDialog(stage);
            if (f != null) downloadDir.setText(f.getAbsolutePath());
        });

        runBtn.setOnAction(e -> runAutomation());

        BorderPane root = new BorderPane();
        root.setTop(form);
        root.setCenter(new VBox(new Label("Logs:"), log));
        root.setBottom(runBox);
        BorderPane.setMargin(runBox, new Insets(0,12,12,12));

        stage.setScene(new Scene(root, 760, 520));
        stage.show();
    }

    private void runAutomation() {
        runBtn.setDisable(true);
        append("Starting automation...");
        String dUrl = downloadUrl.getText().trim();
        String uUrl = uploadUrl.getText().trim();
        Path dDir = Paths.get(downloadDir.getText().trim());
        pool.submit(() -> {
            try {
                var svc = new DownloadUploadService();
                svc.setListener(this::append);
                svc.execute(dUrl, uUrl, dDir);
                append("🎉 All done.");
            } catch (Exception ex) {
                append("❌ Error: " + ex.getMessage());
            } finally {
                Platform.runLater(() -> runBtn.setDisable(false));
            }
        });
    }

    private void append(String line) {
        Platform.runLater(() -> {
            if (!log.getText().isEmpty()) log.appendText("\n");
            log.appendText(line);
        });
    }

    @Override
    public void stop() {
        pool.shutdownNow();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
