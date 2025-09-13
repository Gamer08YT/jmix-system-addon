package de.bytestore.system.view.system;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.Route;
import de.bytestore.system.components.system.StatisticsCard;
import de.bytestore.system.service.SystemStatsService;
import io.jmix.flowui.view.*;
import org.springframework.beans.factory.annotation.Autowired;
import oshi.util.FormatUtil;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

@Route(value = "system", layout = DefaultMainViewParent.class)
@ViewController(id = "system_SystemView")
@ViewDescriptor(path = "system-view.xml")
public class SystemView extends StandardView {
    @Autowired
    private SystemStatsService systemStatsService;

    @ViewComponent
    private StatisticsCard memory;

    @ViewComponent
    private StatisticsCard disk;

    @ViewComponent
    private StatisticsCard cpu;

    private transient ScheduledExecutorService scheduler;
    private transient ScheduledFuture<?> updaterTask;

    /**
     * Handles the {@link AttachEvent} triggered when the UI is attached.
     * Sets up a polling interval to keep the UI updated with system resource statistics and
     * starts a background task to update CPU, memory, and disk usage in regular intervals.
     * The background thread executes these updates safely within the UI thread to ensure proper synchronization.
     *
     * @param event the event associated with attaching the UI, providing access to the associated UI
     */
    @Subscribe
    public void onAttachEvent(final AttachEvent event) {
        UI ui = event.getUI();

        // Enable polling so updates arrive without user interaction (no UI thread blocking)
        ui.setPollInterval(2000);

        // Dedicated daemon thread for periodic sampling
        ThreadFactory tf = r -> {
            Thread t = new Thread(r, "system-stats-updater-" + System.identityHashCode(this));
            t.setDaemon(true);
            return t;
        };
        scheduler = Executors.newSingleThreadScheduledExecutor(tf);

        // Sample every 2 seconds and update the UI safely
        updaterTask = scheduler.scheduleAtFixedRate(() -> {
            if (!ui.isAttached()) {
                return; // UI already detached; nothing to do
            }
            try {
                // Assume values are percent in range 0..100
                // Fetch CPU.
                double cpuPct = systemStatsService.getCPUUsagePercent();
                long cpuFreq = systemStatsService.getCPUFrequency();

                // Fetch Memory.
                double memPct = systemStatsService.getMemoryUsagePercent();
                long memTotal = systemStatsService.getMaxMemory();
                long memUsed = systemStatsService.getMemoryUsage();

                // Fetch Disk.
                double diskPct = systemStatsService.getDiskUsagePercent();
                long diskTotal = systemStatsService.getDiskMax();
                long diskUsed = systemStatsService.getDiskUsage();

                // Update UI within the UI lock
                ui.access(() -> {
                    cpu.setProgress(cpuPct / 100d);
                    cpu.setProgressTooltip(FormatUtil.formatHertz(cpuFreq));

                    memory.setProgress(memPct / 100d);
                    memory.setProgressTooltip(FormatUtil.formatBytes(memUsed) + " / " + FormatUtil.formatBytes(memTotal));

                    disk.setProgress(diskPct / 100d);
                    disk.setProgressTooltip(FormatUtil.formatBytes(diskUsed) + " / " + FormatUtil.formatBytes(diskTotal));
                });
            } catch (Exception ex) {
                // Optional: add logging
                // Optionally, the task could be stopped here
            }
        }, 0, 2, TimeUnit.SECONDS);
    }

    @Subscribe
    public void onDetachEvent(final DetachEvent event) {
        // Stop background task
        if (updaterTask != null && !updaterTask.isCancelled()) {
            updaterTask.cancel(true);
            updaterTask = null;
        }
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
            scheduler = null;
        }

        // Disable polling again
        event.getUI().setPollInterval(-1);
    }
}