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
import oshi.hardware.HWDiskStore;
import oshi.hardware.HWPartition;
import oshi.hardware.NetworkIF;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import de.bytestore.system.model.DriveStore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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

            long totalSpace = 0;
            long usedSpace = 0;

            for (OSFileStore fs : fileSystem.getFileStores()) {
                if ("/".equals(fs.getMount())) { // Only consider the root file system
                    totalSpace = fs.getTotalSpace();
                    usedSpace = totalSpace - fs.getUsableSpace();
                    break;
                }
            }

            double totalDiskUsagePercent = totalSpace > 0
                    ? ((double) usedSpace / totalSpace) * 100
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

            long totalSpace = 0;

            for (OSFileStore fs : fileSystem.getFileStores()) {
                if ("/".equals(fs.getMount())) { // Only consider the root file system
                    totalSpace = fs.getTotalSpace();
                    break;
                }
            }

            systemCacheService.setCached("diskMax", totalSpace);

            return totalSpace;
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

            long usedSpace = 0;

            for (OSFileStore fs : fileSystem.getFileStores()) {
                if ("/".equals(fs.getMount())) { // Only consider the root file system
                    usedSpace = fs.getTotalSpace() - fs.getUsableSpace();
                    break;
                }
            }

            systemCacheService.setCached("diskUsage", usedSpace);

            return usedSpace;
        } else {
            return (long) systemCacheService.getCached("diskUsage");
        }
    }

    /**
     * Retrieves a snapshot of the real (physical) drives and their storage utilization.
     *
     * Only file stores that are backed by real physical media are reported. This deliberately
     * excludes the noise the operating system otherwise exposes as file stores:
     * <ul>
     *     <li>pseudo/virtual file systems without capacity (devfs, tmpfs, nullfs, ...),</li>
     *     <li>network mounts,</li>
     *     <li>mounted disk images / DMGs (their backing {@link HWDiskStore} reports the
     *         model {@code "Disk Image"}),</li>
     *     <li>the many APFS system helper volumes on macOS (e.g. {@code /System/Volumes/VM},
     *         {@code Preboot}) — they share a physical disk with the root volume and are
     *         collapsed into a single entry.</li>
     * </ul>
     *
     * The link between a file store and its physical disk is the mount point, following OSHI's
     * documented correlation of {@link HWPartition#getMountPoint()} with {@link OSFileStore#getMount()}.
     * Per physical disk a single representative file store is kept, preferring the root mount
     * ({@code "/"}) and otherwise the largest one. The used space is calculated as
     * {@code total - usable}, consistent with the aggregated disk statistics.
     *
     * @return a list of {@link DriveStore} snapshots, one per physical drive
     */
    @SuppressWarnings("unchecked")
    public List<DriveStore> getDrives() {
        if (systemCacheService.needCache("drives", TimeUnit.SECONDS.toMillis(30))) {
            FileSystem fileSystem = systemInfo.getOperatingSystem().getFileSystem();

            // 1. Map every mount point to the physical disk backing it, skipping disk images.
            Map<String, HWDiskStore> mountToDisk = new HashMap<>();
            for (HWDiskStore disk : systemInfo.getHardware().getDiskStores()) {
                if (disk.getSize() <= 0 || isDiskImage(disk)) {
                    continue;
                }
                for (HWPartition partition : disk.getPartitions()) {
                    String mount = partition.getMountPoint();
                    if (mount != null && !mount.isBlank()) {
                        mountToDisk.put(mount, disk);
                    }
                }
            }

            // 2. Keep one representative file store per physical disk.
            Map<String, DriveStore> byDisk = new LinkedHashMap<>();
            for (OSFileStore fs : fileSystem.getFileStores(true)) {
                long total = fs.getTotalSpace();
                if (total <= 0) {
                    continue;
                }

                // Only file stores backed by real physical media qualify as a drive.
                HWDiskStore disk = mountToDisk.get(fs.getMount());
                if (disk == null) {
                    continue;
                }

                long free = fs.getUsableSpace();
                long used = total - free;
                String name = (disk.getModel() != null && !disk.getModel().isBlank())
                        ? disk.getModel()
                        : disk.getName();

                DriveStore candidate = new DriveStore(name, fs.getMount(), fs.getType(), total, used, free);
                DriveStore current = byDisk.get(disk.getName());
                if (current == null || isBetterRepresentative(candidate, current)) {
                    byDisk.put(disk.getName(), candidate);
                }
            }

            // 3. Drop disks whose only mounts are macOS system helper volumes.
            List<DriveStore> drives = new ArrayList<>();
            for (DriveStore drive : byDisk.values()) {
                if (!drive.getMount().startsWith("/System/Volumes/")) {
                    drives.add(drive);
                }
            }

            systemCacheService.setCached("drives", drives);

            return drives;
        } else {
            return (List<DriveStore>) systemCacheService.getCached("drives");
        }
    }

    /**
     * Determines whether a physical disk is actually a mounted disk image (DMG) rather than
     * real hardware, based on its reported model.
     *
     * @param disk the physical disk to inspect
     * @return {@code true} if the disk represents a disk image
     */
    private boolean isDiskImage(HWDiskStore disk) {
        String model = disk.getModel();
        return model != null && model.toLowerCase().contains("disk image");
    }

    /**
     * Decides whether {@code candidate} is a better representative for a physical disk than the
     * {@code current} choice. The root file system always wins; otherwise the larger file store
     * is preferred.
     *
     * @param candidate the newly encountered file store snapshot
     * @param current   the currently stored representative
     * @return {@code true} if {@code candidate} should replace {@code current}
     */
    private boolean isBetterRepresentative(DriveStore candidate, DriveStore current) {
        if ("/".equals(candidate.getMount())) {
            return true;
        }
        if ("/".equals(current.getMount())) {
            return false;
        }
        return candidate.getTotal() > current.getTotal();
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