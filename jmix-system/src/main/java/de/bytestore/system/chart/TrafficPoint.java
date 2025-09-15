package de.bytestore.system.chart;

public class TrafficPoint {
    private final long timestamp;
    private final long bytes;

    public TrafficPoint(long timestamp, long bytes) {
        this.timestamp = timestamp;
        this.bytes = bytes;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public long getBytes() {
        return bytes;
    }
}
