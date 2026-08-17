package com.skytex.logging;

import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryAppLogStore {

    static final int CAPACITY = 1000;

    private final Deque<AppLogEntry> buffer = new ArrayDeque<>(CAPACITY);
    private final AtomicLong idCounter = new AtomicLong(0);
    private final Object lock = new Object();

    public AppLogEntry add(String level, String logger, String message, String stackTrace) {
        AppLogEntry entry = new AppLogEntry(
                idCounter.incrementAndGet(),
                java.time.Instant.now(),
                level,
                logger,
                message,
                stackTrace);

        synchronized (lock) {
            if (buffer.size() >= CAPACITY) {
                buffer.removeFirst();
            }
            buffer.addLast(entry);
        }
        return entry;
    }

    public List<AppLogEntry> snapshot() {
        synchronized (lock) {
            return new ArrayList<>(buffer);
        }
    }
}
