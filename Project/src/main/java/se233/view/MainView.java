package se233.view;

import se233.controller.MainController;
import se233.model.*;
import se233.pipeline.ConversionTask;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.util.Callback;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.File;
import java.nio.file.Path;

public class MainView extends BorderPane {
    private final MainController controller = new MainController();
    private Path outputDir;

    public MainView() {
        setPadding(new Insets(10));

        // Drop zone
        VBox dropZone = new VBox();
        dropZone.setStyle("-fx-border-color: #aaa; -fx-border-style: dashed; -fx-padding: 20; -fx-alignment: center;");
        Label dropLabel = new Label("Drop audio files here (.mp3, .wav, .m4a, .flac)");
        dropZone.getChildren().add(dropLabel);

        // Config panel
        ComboBox<AudioFormat> formatBox = new ComboBox<>();
        formatBox.getItems().setAll(AudioFormat.values());
        formatBox.setValue(AudioFormat.MP3);

        ComboBox<Integer> bitrateBox = new ComboBox<>();
        bitrateBox.getItems().addAll(96, 128, 192, 256, 320);
        bitrateBox.setValue(192);

        ComboBox<Integer> sampleRateBox = new ComboBox<>();
        sampleRateBox.getItems().addAll(44100, 48000);
        sampleRateBox.setValue(44100);

        ComboBox<Integer> channelBox = new ComboBox<>();
        channelBox.getItems().addAll(1, 2);
        channelBox.setValue(2);

        Button outputBtn = new Button("Select Output Folder");
        outputBtn.setOnAction(e -> {
            DirectoryChooser chooser = new DirectoryChooser();
            File dir = chooser.showDialog(getScene().getWindow());
            if (dir != null) {
                outputDir = dir.toPath();
            }
        });

        VBox configPanel = new VBox(10,
                new Label("Target Format:"), formatBox,
                new Label("Bitrate (kbps):"), bitrateBox,
                new Label("Sample Rate (Hz):"), sampleRateBox,
                new Label("Channels:"), channelBox,
                outputBtn
        );
        configPanel.setPadding(new Insets(10));

        // Table for tasks
        TableView<ConversionTask> table = new TableView<>(controller.getTasks());
        TableColumn<ConversionTask, String> fileCol = new TableColumn<>("File");
        fileCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFileName()));

        TableColumn<ConversionTask, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> c.getValue().messageProperty());

        TableColumn<ConversionTask, Double> progressCol = new TableColumn<>("Progress");
        progressCol.setCellValueFactory(c -> c.getValue().progressProperty().asObject());
        progressCol.setCellFactory(col -> new TableCell<>() {
            private final ProgressBar bar = new ProgressBar();
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setGraphic(null);
                } else {
                    bar.setProgress(value);
                    setGraphic(bar);
                }
            }
        });

        TableColumn<ConversionTask, Void> previewCol = new TableColumn<>("Preview");
        previewCol.setCellFactory(new Callback<>() {
            @Override
            public TableCell<ConversionTask, Void> call(TableColumn<ConversionTask, Void> param) {
                return new TableCell<>() {
                    final Button btn = new Button("▶");
                    {
                        btn.setOnAction(e -> {
                            ConversionTask task = getTableView().getItems().get(getIndex());
                            Path outPath = task.getOutputPath();
                            if (outPath != null && outPath.toFile().exists()) {
                                Media media = new Media(outPath.toUri().toString());
                                MediaPlayer player = new MediaPlayer(media);
                                player.play();
                            }
                        });
                    }
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(btn);
                        }
                    }
                };
            }
        });

        table.getColumns().addAll(fileCol, statusCol, progressCol, previewCol);

        // Drop zone logic
        dropZone.setOnDragOver(e -> {
            if (e.getDragboard().hasFiles()) e.acceptTransferModes(TransferMode.COPY);
            e.consume();
        });

        dropZone.setOnDragDropped(e -> {
            for (File f : e.getDragboard().getFiles()) {
                try {
                    AudioFile af = new AudioFile(f.toPath());
                    if (outputDir != null) {
                        ConversionConfig cfg = new ConversionConfig(
                                formatBox.getValue(),
                                bitrateBox.getValue(),
                                sampleRateBox.getValue(),
                                channelBox.getValue()
                        );
                        controller.addFile(af, cfg, outputDir);
                    } else {
                        Alert alert = new Alert(Alert.AlertType.WARNING, "Please select output folder first.");
                        alert.showAndWait();
                    }
                } catch (Exception ex) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Unsupported file: " + f.getName());
                    alert.showAndWait();
                }
            }
            e.setDropCompleted(true);
            e.consume();
        });

        setLeft(dropZone);
        setCenter(configPanel);
        setBottom(table);
    }
}
