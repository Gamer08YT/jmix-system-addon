package de.bytestore.system.view.system;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.Route;
import de.bytestore.system.chart.TrafficPoint;
import de.bytestore.system.components.system.StatisticsCard;
import de.bytestore.system.service.SystemStatsService;
import io.jmix.chartsflowui.component.Chart;
import io.jmix.chartsflowui.data.item.SimpleDataItem;
import io.jmix.chartsflowui.kit.component.model.DataSet;
import io.jmix.chartsflowui.kit.data.chart.ListChartItems;
import io.jmix.flowui.view.*;
import org.apache.commons.lang3.RandomUtils;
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

    @ViewComponent
    private Chart trafficChart;

    private transient ScheduledExecutorService scheduler;
    private transient ScheduledFuture<?> updaterTask;

    // Store Traffic Chart Items.
    private final ListChartItems<SimpleDataItem> trafficData = new ListChartItems<>();

    /**
     * Represents the state of whether all progress indicators (CPU, memory, and disk components)
     * are in an indeterminate state.
     *
     * This flag is primarily used to control the visual representation of progress indicators
     * in the user interface, indicating an ongoing process without displaying specific progress values.
     * A value of {@code true} indicates that all progress indicators are set to an indeterminate state,
     * while {@code false} means the indeterminate state is disabled.
     *
     * This variable is defaulted to {@code true} to reflect an indeterminate state initially.
     */
    private boolean indeterminateAll = true;


    /**
     * Handles the {@link BeforeShowEvent} triggered before the UI view is displayed.
     *
     * This method sets all progress indicators (CPU, memory, and disk) to an indeterminate state,
     * indicating ongoing processes without specific progress values.
     *
     * @param event the event associated with the view being shown, providing context and state information
     */
    @Subscribe
    public void onBeforeShow(final BeforeShowEvent event) {
        setIndeterminateAll(true);
    }

    /**
     * Sets the indeterminate state for the progress indicators of CPU, memory, and disk components.
     *
     * This method updates the visual state of progress indicators to reflect an ongoing process
     * without providing specific progress values.
     *
     * @param state true to set all progress indicators to an indeterminate state; false to disable it
     */
    private void setIndeterminateAll(boolean state) {
        cpu.setProgressIndeterminate(state);
        memory.setProgressIndeterminate(state);
        disk.setProgressIndeterminate(state);

        indeterminateAll = state;
    }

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

                long trafficUpload = systemStatsService.getCurrentUpload();
                long trafficDownload = systemStatsService.getCurrentDownload();

                // Update UI within the UI lock
                ui.access(() -> {
                    if (indeterminateAll)
                        setIndeterminateAll(false);

                    // Update CPU Card.
                    cpu.setProgressColored(cpuPct / 100d);
                    cpu.setProgressTooltip(FormatUtil.formatHertz(cpuFreq));

                    // Update Memory Card.
                    memory.setProgressColored(memPct / 100d);
                    memory.setProgressTooltip(FormatUtil.formatBytes(memUsed) + " / " + FormatUtil.formatBytes(memTotal));

                    // Update Disk Card.
                    disk.setProgressColored(diskPct / 100d);
                    disk.setProgressTooltip(FormatUtil.formatBytes(diskUsed) + " / " + FormatUtil.formatBytes(diskTotal));

                    // Update Traffic Chart.
                    addTrafficData(trafficUpload, trafficDownload);
                });
            } catch (Exception ex) {
                // Optional: add logging
                // Optionally, the task could be stopped here
                setIndeterminateAll(true);
            }
        }, 0, 2, TimeUnit.SECONDS);
    }

    /**
     * Adds traffic data for upload and download to the data model and updates the traffic chart.
     *
     * @param trafficUpload the upload traffic amount measured in bytes
     * @param trafficDownload the download traffic amount measured in bytes
     */
    private void addTrafficData(long trafficUpload, long trafficDownload) {
        SimpleDataItem itemIO = new SimpleDataItem(new TrafficPoint(System.currentTimeMillis(), RandomUtils.secure().randomInt(0, 100), RandomUtils.secure().randomInt(0, 100)));

        // Add Item to List.
        trafficData.addItem(itemIO);

        // Update Chart.
        updateTrafficChart();
    }

    /**
     * Updates the traffic chart with the latest data.
     *
     * This method configures the traffic chart by setting a new data set,
     * which uses a data provider to retrieve traffic-related statistics.
     * The data set is categorized by "timestamp" and includes value fields
     * for "upload" and "download" traffic data.
     */
    private void updateTrafficChart() {
        trafficChart.setDataSet(
                new DataSet().withSource(
                        new DataSet.Source<SimpleDataItem>()
                                .withDataProvider(trafficData)
                                .withCategoryField("timestamp")
                                .withValueFields("upload", "download")
                )
        );
    }

    /**
     * Handles the {@link DetachEvent} triggered when the UI is detached.
     *
     * This method performs the following actions:
     * 1. Stops any background tasks related to system resource monitoring, ensuring proper cleanup.
     * 2. Shuts down any active schedulers used for scheduled tasks.
     * 3. Disables polling for the UI to reduce unnecessary resource usage after detachment.
     *
     * @param event the event associated with detaching the UI, providing access to the associated UI
     */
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