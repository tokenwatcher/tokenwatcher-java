package com.tokenwatcher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Map;

/**
 * Base class for monitored LLM clients.
 */
public abstract class BaseMonitoredClient {
    private static final Logger logger = LoggerFactory.getLogger(BaseMonitoredClient.class);

    protected final TokenWatcherConfig config;
    protected final EventBuffer buffer;
    protected final Map<String, Object> defaultMetadata;

    protected BaseMonitoredClient(TokenWatcherConfig config, Map<String, Object> metadata) {
        this.config = config;
        this.buffer = new EventBuffer(config);
        this.defaultMetadata = metadata != null ? Utils.sanitizeMetadata(metadata) : null;
    }

    /**
     * Creates a success event for an LLM API call.
     */
    protected Event createSuccessEvent(
            String provider,
            String model,
            Integer inputTokens,
            Integer outputTokens,
            long latencyMs,
            String context
    ) {
        return Event.builder()
                .timestamp(Instant.now().toString())
                .provider(provider)
                .model(model)
                .inputTokens(inputTokens)
                .outputTokens(outputTokens)
                .latencyMs(latencyMs)
                .success(true)
                .context(context != null ? context : config.getContext())
                .userIdentifier(config.getUserIdentifier())
                .metadata(defaultMetadata)
                .build();
    }

    /**
     * Creates an error event for a failed LLM API call.
     */
    protected Event createErrorEvent(
            String provider,
            String model,
            long latencyMs,
            Throwable error,
            String context
    ) {
        return Event.builder()
                .timestamp(Instant.now().toString())
                .provider(provider)
                .model(model)
                .latencyMs(latencyMs)
                .success(false)
                .errorMessage(Utils.extractErrorMessage(error))
                .errorType(Utils.extractErrorType(error))
                .context(context != null ? context : config.getContext())
                .userIdentifier(config.getUserIdentifier())
                .metadata(defaultMetadata)
                .build();
    }

    /**
     * Gets the context for the current call, either from config or auto-detected.
     */
    protected String getContext() {
        String context = config.getContext();
        if (context == null) {
            context = Utils.getCallerContext();
        }
        return context;
    }

    /**
     * Manually flushes buffered events.
     */
    public void flush() {
        buffer.flush();
    }

    /**
     * Shuts down monitoring and flushes remaining events.
     */
    public void shutdown() {
        buffer.shutdown();
    }
}
