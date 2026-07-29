package de.bytestore.system.view.system;

import com.flowingcode.vaadin.addons.xterm.XTerm;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import de.bytestore.system.chart.TrafficPoint;
import de.bytestore.system.components.system.StatisticsCard;
import de.bytestore.system.model.DriveStore;
import de.bytestore.system.service.LogBufferService;
import de.bytestore.system.service.SystemCacheService;
import de.bytestore.system.service.SystemStatsService;
import de.bytestore.system.service.interfaces.LogUpdater;
import io.jmix.chartsflowui.component.Chart;
import io.jmix.chartsflowui.data.item.SimpleDataItem;
import io.jmix.chartsflowui.kit.component.model.DataSet;
import io.jmix.chartsflowui.kit.data.chart.ListChartItems;
import io.jmix.core.Messages;
import io.jmix.flowui.backgroundtask.BackgroundTask;
import io.jmix.flowui.backgroundtask.BackgroundWorker;
import io.jmix.flowui.backgroundtask.TaskLifeCycle;
import io.jmix.flowui.component.details.JmixDetails;
import io.jmix.flowui.view.*;
import org.springframework.beans.factory.annotation.Autowired;
import oshi.util.FormatUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

    @ViewComponent
    private JmixDetails performanceDetails;

    @ViewComponent
    private JmixDetails drivesDetails;

    @ViewComponent
    private HorizontalLayout drivesBox;

    @Autowired
    private BackgroundWorker backgroundWorker;


    private transient ScheduledExecutorService scheduler;
    private transient ScheduledFuture<?> updaterTask;

    // Store Traffic Chart Items.
    private final ListChartItems<SimpleDataItem> trafficData = new ListChartItems<>();

    // UUID to attach/detach.
    private final String instanceId = java.util.UUID.randomUUID().toString();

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

    // Disk Statistics
    private long diskUsed;
    private long diskTotal;
    private double diskPct;

    // Drive Statistics (one card per mounted file store, keyed by mount point)
    private volatile List<DriveStore> drives;
    private final Map<String, StatisticsCard> driveCards = new LinkedHashMap<>();

    // Memory Statistics
    private long memUsed;
    private long memTotal;
    private double memPct;

    // CPU Statistics
    private long cpuFreq;
    private double cpuPct;

    // Traffic Statistics
    private long trafficDownload;
    private long trafficUpload;
    @Autowired
    private Messages messages;
    @ViewComponent
    private MessageBundle messageBundle;
    @ViewComponent
    private JmixDetails consoleDetails;

    // Store Terminal Instance.
    private XTerm term;
    @Autowired
    private LogBufferService logBufferService;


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

        Optional<UI> ui = event.getSource().getUI();

        backgroundWorker.handle(new BackgroundTask<Object, Object>(TimeUnit.SECONDS.toMillis(1)) {
            @Override
            public Object run(TaskLifeCycle<Object> taskLifeCycle) throws Exception {
                // Update UI if UI Instance is Present.
                ui.ifPresent(SystemView.this::update);

                return null;
            }
        }).execute();

        // Replace missing Locale Messages.
        cpu.setTitle(messageBundle.getMessage("cpu"));
        memory.setTitle(messageBundle.getMessage("memory"));
        disk.setTitle(messageBundle.getMessage("disk"));

        // Append Console.
        this.prepareConsole();
    }

    /**
     * Prepares the console for use by creating and configuring an instance of XTerm.
     * The console is set to occupy the full width and is added to the consoleDetails collection.
     */
    private void prepareConsole() {
        term = new XTerm();
        term.setWidthFull();
        term.setFitOnResize(true);

        consoleDetails.add(term);
    }

    /**
     * Handles the {@link ReadyEvent} triggered when the system view is ready for interaction.
     *
     * This method retrieves the UI from the event source and updates the system resource statistics
     * and UI components if the UI is present.
     *
     * @param event the event associated with the system view being ready, providing access to the source
     */
    @Subscribe
    public void onReady(final ReadyEvent event) {

    }

    /**
     * Updates the system resource statistics and user interface components.
     *
     * This method performs the following tasks:
     * - Retrieves the latest statistics for CPU, memory, disk, and network traffic by invoking the respective query methods.
     * - Updates the UI components safely within the UI lock to reflect the latest resource utilization:
     *   - Sets the progress and tooltip fields for CPU, memory, and disk usage cards.
     *   - Adds new data points to the traffic chart for network upload and download.
     * - If an exception occurs during the update process, the progress indicators are set to an indeterminate state.
     *
     * This method ensures that the UI is refreshed with up-to-date system statistics while handling exceptions gracefully.
     */
    private void update(UI ui) {
        try {
            // Query Utilization if expanded.
            this.queryUtilization();

            // Fetch Traffic (EA)
            this.queryTraffic();

            // Update UI within the UI lock
            ui.access(() -> {
                if (indeterminateAll)
                    setIndeterminateAll(false);

                // Update Utilization Cards if expanded.
                this.updateUtilization();

                // Update Traffic Chart.
                this.updateTraffic();
            });
        } catch (Exception ex) {
            // Optional: add logging
            // Optionally, the task could be stopped here
            setIndeterminateAll(true);
        }
    }

    /**
     * Queries and updates system resource utilization statistics.
     *
     * This method performs the following actions:
     * - Checks if the performance details panel is open.
     * - Invokes {@code queryCPU()} to fetch and update the CPU usage and frequency statistics.
     * - Invokes {@code queryMemory()} to fetch and update memory usage statistics, including total and used memory.
     * - Invokes {@code queryDisk()} to fetch and update disk usage statistics, including total and used disk space.
     *
     * This method enables efficient retrieval and processing of resource utilization data to keep the system view updated.
     */
    private void queryUtilization() {
        if (performanceDetails.isOpened()) {
            // Assume values are percent in range 0..100
            // Fetch CPU.
            this.queryCPU();

            // Fetch Memory.
            this.queryMemory();

            // Fetch Disk.
            this.queryDisk();
        }

        // Fetch Drives.
        if (drivesDetails.isOpened()) {
            this.queryDrives();
        }
    }

    /**
     * Updates the system resource utilization displayed in the performance details section.
     *
     * This method checks if the performance details panel is currently open by calling the
     * `isOpened()` method on the `performanceDetails` object. If the panel is open, it proceeds
     * to update the various resource utilization cards within the UI:
     *
     * - The CPU statistics card is updated by invoking the `updateCPU()` method.
     * - The memory statistics card is updated by invoking the `updateMemory()` method.
     * - The disk statistics card is updated by invoking the `updateDisk()` method.
     *
     * This method ensures that the performance details UI components are refreshed with
     * the most recent resource statistics when displayed to the user.
     */
    private void updateUtilization() {
        if (performanceDetails.isOpened()) {
            // Update CPU Card.
            this.updateCPU();

            // Update Memory Card.
            this.updateMemory();

            // Update Disk Card.
            this.updateDisk();
        }

        // Update Drive Cards.
        if (drivesDetails.isOpened()) {
            this.updateDrives();
        }
    }

    /**
     * Updates the network traffic data and refreshes the traffic chart in the system view.
     *
     * This method retrieves the current upload and download traffic statistics stored in the
     * {@code trafficUpload} and {@code trafficDownload} fields and invokes {@code addTrafficData}
     * to incorporate these values into the data model. The traffic chart is then updated to reflect
     * the latest network activity.
     *
     * The method ensures that the traffic-related UI components are kept up-to-date with the most
     * recent data available, contributing to the overall accuracy of the system view.
     */
    private void updateTraffic() {
        addTrafficData(trafficUpload, trafficDownload);
    }

    /**
     * Updates the disk usage progress indicator and tooltip.
     *
     * This method performs the following actions:
     * - Updates the progress value of the disk progress bar by converting the
     *   current disk usage percentage to a decimal value and passing it to {@code setProgressColored}.
     **/
    private void updateDisk() {
        disk.setProgressColored(diskPct / 100d);
        // Use decimal (GB, 1000^3) units to match how macOS/Finder reports disk capacity,
        // instead of formatBytes() which returns binary (GiB, 1024^3) values.
        disk.setProgressTooltip(FormatUtil.formatBytesDecimal(diskUsed) + " / " + FormatUtil.formatBytesDecimal(diskTotal));
    }

    /**
     * Updates*/
    private void updateMemory() {
        memory.setProgressColored(memPct / 100d);
        memory.setProgressTooltip(FormatUtil.formatBytes(memUsed) + " / " + FormatUtil.formatBytes(memTotal));
    }

    /**
     * Updates the CPU progress indicator with the latest CPU usage and frequency statistics.
     *
     * This method performs the following actions:
     * - Sets the progress value of the CPU progress bar to the current CPU usage percentage
     *   converted to a decimal value.
     * - Updates the tooltip text of the CPU progress bar with the current CPU frequency
     *   formatted as a human-readable string.
     *
     * The progress indicator visually represents the CPU usage, and the tooltip provides
     **/
    private void updateCPU() {
        cpu.setProgressColored(cpuPct / 100d);
        cpu.setProgressTooltip(FormatUtil.formatHertz(cpuFreq));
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

            // Update UI.
            this.update(ui);
        }, 0, 2, TimeUnit.SECONDS);

        // Attach Console.
        logBufferService.attach(ui.getUIId(), line -> term.writeln(line));

    }

    /**
     * Retrieves and updates the current network traffic statistics.
     *
     * This method utilizes the {@code systemStatsService} to fetch:
     * - The current upload traffic rate in kilobits per second (kbit/s) using {@code getCurrentUpload()}.
     * - The current download traffic rate in kilobits per second (kbit/s) using {@code getCurrentDownload()}.
     *
     * The retrieved values are stored in the {@code trafficUpload} and {@code trafficDownload} fields,
     * which can be used by other methods or components for further processing or UI updates.
     */
    private void queryTraffic() {
        trafficUpload = systemStatsService.getCurrentUpload();
        trafficDownload = systemStatsService.getCurrentDownload();
    }


    /**
     * Updates the CPU usage and frequency statistics.
     *
     * This method interacts with the {@code systemStatsService} to:
     * - Retrieve the current CPU usage as a percentage through {@code getCPUUsagePercent()} and store it in the {@code cpuPct} field.
     * - Retrieve the current average CPU frequency in hertz through {@code getCPUFrequency()} and store it in the {@code cpuFreq} field.
     *
     * The retrieved CPU statistics are used by other components or methods within the class
     * to update the system's CPU-related information in the UI or for internal processing.
     */
    private void queryCPU() {
        cpuPct = systemStatsService.getCPUUsagePercent();
        cpuFreq = systemStatsService.getCPUFrequency();
    }

    /**
     * Retrieves and updates the current memory usage statistics including the percentage of
     * used memory, total memory, and total used memory.
     *
     * This method utilizes the {@code systemStatsService} to:
     * - Fetch the percentage of used memory through {@code getMemoryUsagePercent()}.
     * - Retrieve the total memory capacity of the system through {@code getMaxMemory()}.
     * - Determine the current memory usage in bytes through {@code getMemoryUsage()}.
     *
     * The retrieved values are stored in class-level fields for memory usage percentage,
     * total memory, and used memory to be utilized by other methods or components within the class.
     */
    private void queryMemory() {
        memPct = systemStatsService.getMemoryUsagePercent();
        memTotal = systemStatsService.getMaxMemory();
        memUsed = systemStatsService.getMemoryUsage();
    }

    /**
     * Retrieves and updates the current disk usage statistics including the percentage of
     * used disk space, total disk capacity, and total used disk space.
     *
     * This method utilizes the {@code systemStatsService} to:
     * - Fetch the percentage of used disk space through {@code getDiskUsagePercent()}.
     * - Retrieve the total disk space in bytes through {@code getDiskMax()}.
     * - Determine the total used disk space in bytes through {@code getDiskUsage()}.
     *
     * The retrieved values are stored in class-level fields for disk usage, total capacity,
     * and percentage to be used by other methods or components within the class.
     */
    private void queryDisk() {
        diskPct = systemStatsService.getDiskUsagePercent();
        diskTotal = systemStatsService.getDiskMax();
        diskUsed = systemStatsService.getDiskUsage();
    }

    /**
     * Retrieves a snapshot of all mounted drives and their storage utilization
     * through {@code getDrives()} and stores it in the {@code drives} field for
     * later rendering by {@code updateDrives()}.
     */
    private void queryDrives() {
        drives = systemStatsService.getDrives();
    }

    /**
     * Synchronizes the drive cards displayed in the drives details section with the
     * latest {@code drives} snapshot.
     *
     * For every drive a {@link StatisticsCard} is created on first appearance and reused
     * afterwards (keyed by mount point) to avoid flicker and needless DOM churn. Existing
     * cards get their progress and tooltip refreshed, while cards for drives that are no
     * longer present (e.g. removed USB media) are detached.
     */
    private void updateDrives() {
        if (drives == null) {
            return;
        }

        // Track which mounts are still present so we can prune stale cards afterwards.
        java.util.Set<String> presentMounts = new java.util.HashSet<>();

        for (DriveStore drive : drives) {
            presentMounts.add(drive.getMount());

            StatisticsCard card = driveCards.get(drive.getMount());
            if (card == null) {
                card = new StatisticsCard();
                card.setImage("hdd.svg");
                driveCards.put(drive.getMount(), card);
                drivesBox.add(card);
            }

            card.setTitle(drive.getMount());
            card.setProgressColored(drive.getUsagePercent() / 100d);
            card.setProgressTooltip(FormatUtil.formatBytesDecimal(drive.getUsed())
                    + " / " + FormatUtil.formatBytesDecimal(drive.getTotal()));
        }

        // Remove cards for drives that disappeared since the last update.
        driveCards.entrySet().removeIf(entry -> {
            if (!presentMounts.contains(entry.getKey())) {
                drivesBox.remove(entry.getValue());
                return true;
            }
            return false;
        });
    }

    /**
     * Adds traffic data for upload and download to the data model and updates the traffic chart.
     *
     * @param trafficUpload the upload traffic amount measured in bytes
     * @param trafficDownload the download traffic amount measured in bytes
     */
    private void addTrafficData(long trafficUpload, long trafficDownload) {
        SimpleDataItem itemIO = new SimpleDataItem(new TrafficPoint(System.currentTimeMillis(), trafficUpload, trafficDownload));

        // Remove first Item if List is bigger than 100 Items.
        if (trafficData.getItems().size() > 100) {
            trafficData.getItems().remove(0);
        }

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
        UI ui = event.getUI();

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

        // Detach from log buffer service.
        logBufferService.detach(ui.getUIId(), instanceId);
    }
}