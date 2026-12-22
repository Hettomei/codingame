package com.equipothee.helloworld;

import java.util.ArrayList;
import java.util.List;

public class LogManager {
    private static final LogManager INSTANCE = new LogManager();
    private final StringBuilder logBuilder = new StringBuilder();
    private final List<LogListener> listeners = new ArrayList<>();

    public interface LogListener {
        void onNewLog(String logLine);
    }

    public static LogManager getInstance() {
        return INSTANCE;
    }

    public synchronized void appendLog(String logLine) {
        logBuilder.append(logLine);
        for (LogListener listener : listeners) {
            listener.onNewLog(logLine);
        }
    }

    public synchronized String getLogs() {
        return logBuilder.toString();
    }

    public synchronized void addListener(LogListener listener) {
        listeners.add(listener);
    }

    public synchronized void removeListener(LogListener listener) {
        listeners.remove(listener);
    }
}
