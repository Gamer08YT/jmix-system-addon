package de.bytestore.system.service;

import com.flowingcode.vaadin.addons.xterm.TerminalHistory;
import de.bytestore.system.service.interfaces.LogUpdater;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
@Service
public class LogBufferService {
    private final List<String> logs = new CopyOnWriteArrayList<>();

    private PrintStream originalOut;
    private PrintStream originalErr;
    private HashMap<Integer, LogUpdater> attachedConsoles = new HashMap();

    @PostConstruct
    public void startListening() {
        originalOut = System.out;
        originalErr = System.err;

        System.setOut(createInterceptingPrintStream(originalOut, "OUT"));
        System.setErr(createInterceptingPrintStream(originalErr, "ERR"));
    }

    @PreDestroy
    public void stopListening() {
        if (originalOut != null) {
            System.setOut(originalOut);
        }

        if (originalErr != null) {
            System.setErr(originalErr);
        }
    }

    public List<String> getLogs() {
        return List.copyOf(logs);
    }

    public String[] getLogsAsArray() {
        return logs.toArray(String[]::new);
    }

    public void clearLogs() {
        logs.clear();
    }

    private PrintStream createInterceptingPrintStream(PrintStream originalPrintStream, String level) {
        return new PrintStream(new OutputStream() {

            private final StringBuilder currentLine = new StringBuilder();

            @Override
            public synchronized void write(int b) {
                originalPrintStream.write(b);

                char character = (char) b;

                if (character == '\n') {
                    addLogLine(level, currentLine.toString());
                    currentLine.setLength(0);
                } else if (character != '\r') {
                    currentLine.append(character);
                }
            }

            @Override
            public synchronized void flush() {
                originalPrintStream.flush();
            }
        }, true, StandardCharsets.UTF_8);
    }

    private void addLogLine(String level, String line) {
        if (!line.isBlank()) {
            // Send to attached consoles.
            for (LogUpdater logUpdater : attachedConsoles.values()) {
                logUpdater.onLog(line);
            }

            // Update the log line with the specified level
            logs.add("[" + level + "] " + line);
        }
    }

    /**
     * Attaches a {@link LogUpdater} instance to a specific UI identified by the given UI ID.
     * This allows the specified {@link LogUpdater} to handle log updates for the associated UI.
     *
     * @param uiId the unique identifier of the UI to which the {@link LogUpdater} is to be attached
     * @param logUpdater an instance of {@link LogUpdater} that will receive log updates for the specified UI
     */
    public void attach(int uiId, LogUpdater logUpdater) {
        // Send old logs.
        logs.forEach(logUpdater::onLog);

        // Put into array.
        attachedConsoles.put(uiId, logUpdater);
    }

    /**
     * Detaches a {@link LogUpdater} instance associated with a specific UI identified by the given UI ID.
     * This stops the {@link LogUpdater} from receiving log updates for the specified UI.
     *
     * @param uiId the unique identifier of the UI whose {@link LogUpdater} is to be detached
     * @param instanceId the identifier of the specific instance being detached
     */
    public void detach(int uiId, String instanceId) {
        attachedConsoles.remove(uiId);
    }
}

