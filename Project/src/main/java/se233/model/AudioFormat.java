package se233.model;

public enum AudioFormat {
    MP3("mp3"),
    WAV("wav"),
    M4A("m4a"),
    FLAC("flac");

    private final String ext;

    AudioFormat(String ext) {
        this.ext = ext;
    }

    public String ext() {
        return ext;
    }

    public static AudioFormat fromFileName(String name) {
        String lower = name.toLowerCase();
        if (lower.endsWith(".mp3")) return MP3;
        if (lower.endsWith(".wav")) return WAV;
        if (lower.endsWith(".m4a")) return M4A;
        if (lower.endsWith(".flac")) return FLAC;
        throw new IllegalArgumentException("Unsupported format: " + name);
    }
}
