package de.bytestore.system.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import oshi.ffm.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.NetworkIF;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * The {@code SystemStatsService} class provides methods to fetch system-level
 * statistics such as memory usage, CPU usage, and disk usage.
 * It relies on the OSHI library to retrieve hardware and operating system information.
 *
 * This class is registered as both a Spring {@link Component} and {@link Service}.
 */
@Component
@Service("system_systemStatsService")
public class SystemStatsService {
    private static final Logger log = LoggerFactory.getLogger(SystemStatsService.class);

    @Autowired
    private SystemCacheService systemCacheService;

    // Store System Info Instance.
    private final SystemInfo systemInfo = new SystemInfo();

    @EventListener
    public void onApplicationStarted(final ApplicationStartedEvent event) {
        if(systemInfo.getOperatingSystem() == null)
            log.error("Unable to initialize oshi.");
        else
            log.info("Initialized oshi.");
    }



    /**
     * Retrieves the current memory usage as a percentage.
     * The memory usage is calculated based on the total memory and the available memory.
     *
     * @return the memory usage percentage, calculated as (used memory / total memory) * 100
     */
    public double getMemoryUsagePercent() {
        if (systemCacheService.needCache("memoryPercent", TimeUnit.SECONDS.toMillis(1))) {
            GlobalMemory memory = systemInfo.getHardware().getMemory();

            long totalMemory = memory.getTotal();
            long availableMemory = memory.getAvailable();
            long usedMemory = totalMemory - availableMemory;
            double memoryUsage = ((double) usedMemory / totalMemory) * 100;

            systemCacheService.setCached("memoryPercent", memoryUsage);

            return memoryUsage;
        } else {
            return (double) systemCacheService.getCached("memoryPercent");
        }
    }

    /**
     * Retrieves the current CPU usage as a percentage.
     * The method calculates CPU usage by measuring the system CPU load
     * over a one-second interval.
     *
     * @return the CPU usage percentage, calculated as a value between 0 and 100
     */
    public double getCPUUsagePercent() {
        if (systemCacheService.needCache("cpuPercent", TimeUnit.SECONDS.toMillis(1))) {
            CentralProcessor processor = systemInfo.getHardware().getProcessor();

            long[] prevTicks = processor.getSystemCpuLoadTicks();

            try {
                Thread.sleep(1000); // wait a second to get a proper measurement
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            long[] ticks = processor.getSystemCpuLoadTicks();
            double cpuLoad = processor.getSystemCpuLoadBetweenTicks(prevTicks) * 100;

            systemCacheService.setCached("cpuPercent", cpuLoad);

            return cpuLoad;
        } else {
            return (double) systemCacheService.getCached("cpuPercent");
        }
    }

    /**
     * Retrieves the current disk usage as a percentage.
     * The method calculates disk usage by summing up the used and total space
     * across all valid file stores and then determining the percentage of used space.
     *
     * @return the disk usage percentage, calculated as (used space / total space) * 100
     */
    public double getDiskUsagePercent() {
        if (systemCacheService.needCache("diskPercent", TimeUnit.SECONDS.toMillis(30))) {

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

            systemCacheService.setCached("diskPercent", totalDiskUsagePercent);

            return totalDiskUsagePercent;
        } else {
            return (double) systemCacheService.getCached("diskPercent");
        }
    }

    /**
     * Calculates the total maximum disk space across all valid file stores in the system.
     * The calculation sums up the total space of each file store that has a positive total space.
     *
     * @return the total maximum disk space in bytes as a double
     */
    public long getDiskMax() {
        if (systemCacheService.needCache("diskMax", TimeUnit.SECONDS.toMillis(30))) {
            FileSystem fileSystem = systemInfo.getOperatingSystem().getFileSystem();

            long totalSpaceAll = 0;

            for (OSFileStore fs : fileSystem.getFileStores()) {
                long total = fs.getTotalSpace();

                if (total > 0) {
                    totalSpaceAll += total;
                }
            }

            systemCacheService.setCached("diskMax", totalSpaceAll);

            return totalSpaceAll;
        } else {
            return (long) systemCacheService.getCached("diskMax");
        }
    }

    /**
     * Calculates the total used disk space across all valid file stores in the system.
     * The calculation is based on the total space and the usable space of each file store.
     *
     * @return the total used disk space in bytes as a double
     */
    public long getDiskUsage() {
        if (systemCacheService.needCache("diskUsage", TimeUnit.SECONDS.toMillis(30))) {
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

            systemCacheService.setCached("diskUsage", usedSpaceAll);

            return usedSpaceAll;
        } else {
            return (long) systemCacheService.getCached("diskUsage");
        }
    }

    /**
     * Retrieves the average CPU frequency across all cores.
     * The method fetches the current frequencies of all CPU cores
     * and calculates the average value.
     *
     * @return the average CPU frequency in hertz as a long
     */
    public long getCPUFrequency() {
        if (systemCacheService.needCache("cpuFreq", TimeUnit.SECONDS.toMillis(1))) {
            long[] freqs = systemInfo.getHardware().getProcessor().getCurrentFreq();
            long valueIO = (long) Arrays.stream(freqs).average().orElse(0.0);


            systemCacheService.setCached("cpuFreq", valueIO);

            return valueIO;
        } else {
            return (long) systemCacheService.getCached("cpuFreq");
        }
    }

    /**
     * Retrieves the maximum total memory capacity of the system.
     * The method fetches the total physical memory available in the system.
     *
     * @return the total physical memory in bytes as a double
     */
    public long getMaxMemory() {
        if (systemCacheService.needCache("memoryMax", TimeUnit.MINUTES.toMillis(1))) {
            long valueIO = systemInfo.getHardware().getMemory().getTotal();

            systemCacheService.setCached("memoryMax", valueIO);

            return valueIO;
        } else {
            return (long) systemCacheService.getCached("memoryMax");
        }
    }

    /**
     * Retrieves the current memory usage in bytes.
     * The memory usage is calculated as the difference between the total memory
     * capacity of the system and the available memory.
     *
     * @return the memory usage in bytes as a double
     */
    public long getMemoryUsage() {
        if (systemCacheService.needCache("memoryUsage", TimeUnit.SECONDS.toMillis(1))) {
            long valueIO = getMaxMemory() - systemInfo.getHardware().getMemory().getAvailable();

            systemCacheService.setCached("memoryUsage", valueIO);

            return valueIO;
        } else {
            return (long) systemCacheService.getCached("memoryUsage");
        }
    }

    /**
     * Retrieves the current upload rate in kilobits per second (kbit/s).
     * This value is measured as the aggregated upload rate across all network interfaces
     * over a specified interval, typically 1 second.
     *
     * @return the current upload rate in kbit/s as a long value
     */
    public long getCurrentUpload() {
        if (systemCacheService.needCache("currentUpload", TimeUnit.SECONDS.toMillis(1))) {
            long valueIO = measureNetworkRate(true, 1000);

            systemCacheService.setCached("currentUpload", valueIO);

            return valueIO;
        } else {
            return (long) systemCacheService.getCached("currentUpload");
        }
    }

    /**
     * Retrieves the current download rate in kilobits per second (kbit/s).
     * This value is measured as the aggregated download rate across all network
     * interfaces over a specified interval, typically 1 second.
     *
     * @return the current download rate in kbit/s as a long value
     */
    public long getCurrentDownload() {
        if (systemCacheService.needCache("currentDownload", TimeUnit.SECONDS.toMillis(1))) {
            long valueIO = measureNetworkRate(false, 1000);

            systemCacheService.setCached("currentDownload", valueIO);

            return valueIO;
        } else {
            return (long) systemCacheService.getCached("currentDownload");
        }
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


}