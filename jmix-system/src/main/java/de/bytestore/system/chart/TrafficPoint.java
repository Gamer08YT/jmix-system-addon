package de.bytestore.system.chart;

/**
 * Represents a point in time for monitoring network traffic data.
 * This class models the upload and download traffic with an associated timestamp.
 */
public class TrafficPoint {
    private final long timestamp;
    private final long upload;
    private final long download;

    /**
     * Constructs a TrafficPoint object with the specified timestamp, upload traffic, and download traffic values.
     *
     * @param timestamp the timestamp representing the specific point in time
     * @param upload the amount of upload traffic measured in bytes
     * @param download the amount of download traffic measured in bytes
     */
    public TrafficPoint(long timestamp, long upload, long download) {
        this.timestamp = timestamp;
        this.upload = upload;
        this.download = download;
    }


    /**
     * Retrieves the timestamp associated with this TrafficPoint.
     *
     * @return the timestamp representing the specific point in time
     */
    public long getTimestamp() {
        return timestamp;
    }


    /**
     * Retrieves the upload traffic value associated with this TrafficPoint.
     *
     * @return the amount of upload traffic measured in bytes
     */
    public long getUpload() {
        return upload;
    }

    /**
     * Retrieves the download traffic value associated with this TrafficPoint.
     *
     * @return the amount of download traffic measured in bytes
     */
    public long getDownload() {
        return download;
    }
}
