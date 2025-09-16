package se233.pipeline;

import javafx.concurrent.Task;
import se233.model.*;

import net.bramp.ffmpeg.*;
import net.bramp.ffmpeg.builder.FFmpegBuilder;

import java.nio.file.Path;

public class ConversionTask extends Task<Void> {
    private final AudioFile inputFile;
    private final ConversionConfig config;
    private final Path outputDir;
    private Path outputPath;

    public ConversionTask(AudioFile inputFile, ConversionConfig config, Path outputDir) {
        this.inputFile = inputFile;
        this.config = config;
        this.outputDir = outputDir;
    }

    @Override
    protected Void call() throws Exception {
        try {
            String baseName = inputFile.getName().replaceFirst("\\.[^.]+$", "");
            outputPath = outputDir.resolve(baseName + "." + config.getTargetFormat().ext());

            FFmpeg ffmpeg = new FFmpeg();
            FFprobe ffprobe = new FFprobe();

            FFmpegBuilder builder = new FFmpegBuilder()
                    .setInput(inputFile.getPath().toString())
                    .overrideOutputFiles(true)
                    .addOutput(outputPath.toString())
                    .setFormat(config.getTargetFormat().ext())
                    .setAudioBitRate(config.getBitrateKbps() * 1000L)
                    .setAudioChannels(config.getChannels())
                    .setAudioSampleRate(config.getSampleRate())
                    .done();

            FFmpegExecutor executor = new FFmpegExecutor(ffmpeg, ffprobe);

            updateMessage("Processing");
            executor.createJob(builder, progress -> {
                if (progress.out_time_ns > 0 && progress.duration_ns > 0) {
                    updateProgress(progress.out_time_ns, progress.duration_ns);
                }
            }).run();

            updateMessage("Done");
        } catch (Exception e) {
            updateMessage("Failed");
            throw new ConversionException("Failed converting " + inputFile.getName(), e);
        }
        return null;
    }

    public String getFileName() {
        return inputFile.getName();
    }

    public Path getOutputPath() {
        return outputPath;
    }
}
