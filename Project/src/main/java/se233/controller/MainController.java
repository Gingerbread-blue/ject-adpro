package se233.controller;

import se233.model.*;
import se233.pipeline.ConversionTask;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainController {
    private final ObservableList<ConversionTask> tasks = FXCollections.observableArrayList();
    private final ExecutorService pool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

    public ObservableList<ConversionTask> getTasks() {
        return tasks;
    }

    public void addFile(AudioFile file, ConversionConfig config, Path outputDir) {
        ConversionTask task = new ConversionTask(file, config, outputDir);
        tasks.add(task);
        pool.submit(task);
    }
}
