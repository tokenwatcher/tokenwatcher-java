package com.tokenwatcher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Thread-safe event buffer with automatic flushing.
 */
public class EventBuffer {
    private static final Logger logger = LoggerFactory.getLogger(EventBuffer.class);

    private final TokenWatcherConfig config;
    private final EventSender sender;
    private final List<Event> buffer;
    private final Lock lock;
    private final ScheduledExecutorService scheduler;
    private volatile boolean running;

    public EventBuffer(TokenWatcherConfig config) {
        this.config = config;
        this.sender = new EventSender(config);
        this.buffer = new ArrayList<>();
        this.lock = new ReentrantLock();
        this.running = false;

        if (config.isEnabled()) {
            this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "tokenwatcher-flush");
                t.setDaemon(true);
                return t;
            });
            startFlushThread();
        } else {
            this.scheduler = null;
        }

        // Register shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
    }

    /**
     * Adds an event to the buffer.
     *
     * @param event Event to add
     */
    public void addEvent(Event event) {
        if (!config.isEnabled()) {
            return;
        }

        int bufferSize;
        lock.lock();
        try {
            buffer.add(event);
            bufferSize = buffer.size();
        } finally {
            lock.unlock();
        }

        // Auto-flush if buffer is full
        if (bufferSize >= config.getBufferSize()) {
            logger.debug("Buffer full ({} events), triggering flush", bufferSize);
            flush();
        }
    }

    /**
     * Flushes all buffered events to the backend.
     */
    public void flush() {
        if (!config.isEnabled()) {
            return;
        }

        List<Event> eventsToSend;
        lock.lock();
        try {
            if (buffer.isEmpty()) {
                return;
            }

            eventsToSend = new ArrayList<>(buffer);
            buffer.clear();
        } finally {
            lock.unlock();
        }

        logger.debug("Flushing {} events", eventsToSend.size());
        sender.sendBatch(eventsToSend);
    }

    /**
     * Starts the background flush thread.
     */
    private void startFlushThread() {
        running = true;
        scheduler.scheduleAtFixedRate(
                this::periodicFlush,
                config.getFlushInterval(),
                config.getFlushInterval(),
                TimeUnit.SECONDS
        );
        logger.debug("Started flush thread with interval {}s", config.getFlushInterval());
    }

    /**
     * Periodically flushes events in background thread.
     */
    private void periodicFlush() {
        try {
            flush();
        } catch (Exception e) {
            logger.error("Error in periodic flush: {}", e.getMessage(), e);
        }
    }

    /**
     * Shuts down the buffer and flushes remaining events.
     */
    public void shutdown() {
        logger.debug("Shutting down event buffer");
        running = false;

        // Shutdown scheduler
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(2, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        // Final flush of remaining events
        try {
            flush();
        } catch (Exception e) {
            logger.error("Error during shutdown flush: {}", e.getMessage());
        }

        // Close sender
        sender.close();
        logger.debug("Event buffer shutdown complete");
    }
}
