package de.bytestore.system.service;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;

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
    public double getMemoryUsage() {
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
    public double getCPUUsage() {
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
    public double getDiskUsage() {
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

}
