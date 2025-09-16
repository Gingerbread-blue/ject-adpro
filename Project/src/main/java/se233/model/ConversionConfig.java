package se233.model;

public class ConversionConfig {
    private final AudioFormat targetFormat;
    private final int bitrateKbps;
    private final int sampleRate;
    private final int channels;

    public ConversionConfig(AudioFormat targetFormat, int bitrateKbps, int sampleRate, int channels) {
        this.targetFormat = targetFormat;
        this.bitrateKbps = bitrateKbps;
        this.sampleRate = sampleRate;
        this.channels = channels;
    }

    public AudioFormat getTargetFormat() {
        return targetFormat;
    }

    public int getBitrateKbps() {
        return bitrateKbps;
    }

    public int getSampleRate() {
        return sampleRate;
    }

    public int getChannels() {
        return channels;
    }
}
