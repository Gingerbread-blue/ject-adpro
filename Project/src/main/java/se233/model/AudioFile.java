package se233.model;

import java.nio.file.Path;

public class AudioFile {
    private final Path path;
    private final AudioFormat format;

    public AudioFile(Path path) {
        this.path = path;
        this.format = AudioFormat.fromFileName(path.getFileName().toString());
    }

    public Path getPath() {
        return path;
    }

    public AudioFormat getFormat() {
        return format;
    }

    public String getName() {
        return path.getFileName().toString();
    }
}
