package de.bytestore.system.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.NetworkIF;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;

import java.util.Arrays;
import java.util.List;

/**
 * The {@code SystemStatsService} class provides methods to fetch system-level
 * statistics such as memory usage, CPU usage, and disk usage.
 * It relies on the OSHI library to retrieve hardware and operating system information.
 *
 * This class is registered as both a Spring {@link Component} and {@link Service}.
 */
@Component
@Service
public class SystemStatsService {
    private final SystemInfo systemInfo = new SystemInfo();

    /**
     * Retrieves the current memory usage as a percentage.
     * The memory usage is calculated based on the total memory and the available memory.
     *
     * @return the memory usage percentage, calculated as (used memory / total memory) * 100
     */
    @Cacheable(value = "systemStats", key = "memoryUsagePercent")
    public double getMemoryUsagePercent() {
        GlobalMemory memory = systemInfo.getHardware().getMemory();

        long totalMemory = memory.getTotal();
        long availableMemory = memory.getAvailable();
        long usedMemory = totalMemory - availableMemory;
        double memoryUsage = ((double) usedMemory / totalMemory) * 100;

        return memoryUsage;
    }

    /**
     * Retrieves the current CPU usage as a percentage.
     * The method calculates CPU usage by measuring the system CPU load
     * over a one-second interval.
     *
     * @return the CPU usage percentage, calculated as a value between 0 and 100
     */
    @Cacheable(value = "systemStats", key = "cpuUsagePercent")
    public double getCPUUsagePercent() {
        CentralProcessor processor = systemInfo.getHardware().getProcessor();

        long[] prevTicks = processor.getSystemCpuLoadTicks();

        try {
            Thread.sleep(1000); // wait a second to get a proper measurement
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        long[] ticks = processor.getSystemCpuLoadTicks();
        double cpuLoad = processor.getSystemCpuLoadBetweenTicks(prevTicks) * 100;

        return cpuLoad;
    }

    /**
     * Retrieves the current disk usage as a percentage.
     * The method calculates disk usage by summing up the used and total space
     * across all valid file stores and then determining the percentage of used space.
     *
     * @return the disk usage percentage, calculated as (used space / total space) * 100
     */
    @Cacheable(value = "systemStats", key = "diskUsagePercent")
    public double getDiskUsagePercent() {
        FileSystem fileSystem = systemInfo.getOperatingSystem().getFileSystem();

        long totalSpaceAll = 0;
        long usedSpaceAll = 0;

        for (OSFileStore fs : fileSystem.getFileStores()) {
            long total = fs.getTotalSpace();
            long usable = fs.getUsableSpace();
            long used = total - usable;

            if (total > 0) {
                totalSpaceAll += total;
                usedSpaceAll += used;
            }
        }

        double totalDiskUsagePercent = totalSpaceAll > 0
                ? ((double) usedSpaceAll / totalSpaceAll) * 100
                : 0;

        return totalDiskUsagePercent;
    }

    /**
     * Calculates the total maximum disk space across all valid file stores in the system.
     * The calculation sums up the total space of each file store that has a positive total space.
     *
     * @return the total maximum disk space in bytes as a double
     */
    @Cacheable(value = "systemStats", key = "diskMax")
    public long getDiskMax() {
        FileSystem fileSystem = systemInfo.getOperatingSystem().getFileSystem();

        long totalSpaceAll = 0;

        for (OSFileStore fs : fileSystem.getFileStores()) {
            long total = fs.getTotalSpace();

            if (total > 0) {
                totalSpaceAll += total;
            }
        }

        return totalSpaceAll;
    }

    /**
     * Calculates the total used disk space across all valid file stores in the system.
     * The calculation is based on the total space and the usable space of each file store.
     *
     * @return the total used disk space in bytes as a double
     */
    @Cacheable(value = "systemStats", key = "diskUsed")
    public long getDiskUsage() {
        FileSystem fileSystem = systemInfo.getOperatingSystem().getFileSystem();

        long totalSpaceAll = 0;
        long usedSpaceAll = 0;

        for (OSFileStore fs : fileSystem.getFileStores()) {
            long total = fs.getTotalSpace();
            long usable = fs.getUsableSpace();
            long used = total - usable;

            if (total > 0) {
                totalSpaceAll += total;
                usedSpaceAll += used;
            }
        }

        return usedSpaceAll;
    }

    /**
     * Retrieves the average CPU frequency across all cores.
     * The method fetches the current frequencies of all CPU cores
     * and calculates the average value.
     *
     * @return the average CPU frequency in hertz as a long
     */
    @Cacheable(value = "systemStats", key = "cpuFrequency")
    public long getCPUFrequency() {
        long[] freqs = systemInfo.getHardware().getProcessor().getCurrentFreq();

        return (long) Arrays.stream(freqs).average().orElse(0.0);
    }

    /**
     * Retrieves the maximum total memory capacity of the system.
     * The method fetches the total physical memory available in the system.
     *
     * @return the total physical memory in bytes as a double
     */
    @Cacheable(value = "systemStats", key = "memoryMax")
    public long getMaxMemory() {
        return systemInfo.getHardware().getMemory().getTotal();
    }

    /**
     * Retrieves the current memory usage in bytes.
     * The memory usage is calculated as the difference between the total memory
     * capacity of the system and the available memory.
     *
     * @return the memory usage in bytes as a double
     */
    @Cacheable(value = "systemStats", key = "memoryUsage")
    public long getMemoryUsage() {
        return getMaxMemory() - systemInfo.getHardware().getMemory().getAvailable();
    }

    /**
     * Retrieves the current upload rate in kilobits per second (kbit/s).
     * This value is measured as the aggregated upload rate across all network interfaces
     * over a specified interval, typically 1 second.
     *
     * @return the current upload rate in kbit/s as a long value
     */
    @Cacheable(value = "systemStats", key = "networkUpload")
    public long getCurrentUpload() {
        return measureNetworkRate(true, 1000);
    }

    /**
     * Retrieves the current download rate in kilobits per second (kbit/s).
     * This value is measured as the aggregated download rate across all network
     * interfaces over a specified interval, typically 1 second.
     *
     * @return the current download rate in kbit/s as a long value
     */
    @Cacheable(value = "systemStats", key = "networkDownload")
    public long getCurrentDownload() {
        return measureNetworkRate(false, 1000);
    }

    /**
     * Measures the network data rate (either upload or download) over a specified interval.
     * The method calculates the rate by measuring the bytes sent or received across all
     * network interfaces at the beginning and end of the interval and then dividing
     * the byte difference by the elapsed time.
     *
     * The returned value is in kilobits per second (kbit/s, decimal; 1 kbit = 1000 bit).
     *
     * @param upload           if true, calculates the upload rate; otherwise the download rate
     * @param intervalMillis   the interval duration in milliseconds over which the network rate is measured
     * @return the measured network rate in kbit/s as a long value
     */
    private long measureNetworkRate(boolean upload, long intervalMillis) {
        List<NetworkIF> nics = systemInfo.getHardware().getNetworkIFs();

        // Initiale Messung
        long bytesStart = 0L;
        for (NetworkIF nic : nics) {
            nic.updateAttributes();
            bytesStart += upload ? nic.getBytesSent() : nic.getBytesRecv();
        }
        long t0 = System.currentTimeMillis();

        // Intervall warten
        try {
            Thread.sleep(Math.max(1, intervalMillis));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return 0L;
        }

        // Zweite Messung
        long bytesEnd = 0L;
        for (NetworkIF nic : nics) {
            nic.updateAttributes();
            bytesEnd += upload ? nic.getBytesSent() : nic.getBytesRecv();
        }
        long t1 = System.currentTimeMillis();

        long deltaBytes = Math.max(0L, bytesEnd - bytesStart);
        long elapsedMs = Math.max(1L, t1 - t0);

        // kbit/s (1 kbit = 1000 bit). Numerisch entspricht "bits/ms" -> "kbit/s".
        return (long) Math.floor((deltaBytes * 8.0) / elapsedMs);
    }

    /**
     * Clears all entries from the cache associated with traffic statistics.
     *
     * This method uses the @CacheEvict annotation to explicitly remove all entries
     * from the specified cache "trafficStats". It is typically used to ensure that
     * outdated or invalid cache data is removed, allowing fresh data to be retrieved
     * from the source on subsequent requests.
     */
    @CacheEvict(value = "systemStats", allEntries = true)
    public void clearCache() {
    }
}