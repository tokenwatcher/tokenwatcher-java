package com.tokenwatcher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Configuration for TokenWatcher monitoring.
 */
public class TokenWatcherConfig {
    private static final Logger logger = LoggerFactory.getLogger(TokenWatcherConfig.class);

    private static final String DEFAULT_BASE_URL = "https://www.token-watcher.com";
    private static final int DEFAULT_BUFFER_SIZE = 100;
    private static final int DEFAULT_FLUSH_INTERVAL = 10;
    private static final int DEFAULT_TIMEOUT = 5000;
    private static final int DEFAULT_MAX_RETRIES = 3;

    private final String apiKey;
    private final String baseUrl;
    private final String context;
    private final String userIdentifier;
    private final int bufferSize;
    private final int flushInterval;
    private final boolean enabled;
    private final int timeout;
    private final int maxRetries;

    private TokenWatcherConfig(Builder builder) {
        this.apiKey = builder.apiKey;
        this.baseUrl = builder.baseUrl != null ? builder.baseUrl.replaceAll("/$", "") : DEFAULT_BASE_URL;
        this.context = builder.context != null ? builder.context : System.getenv("TOKENWATCHER_CONTEXT");
        this.userIdentifier = builder.userIdentifier;
        this.bufferSize = builder.bufferSize;
        this.flushInterval = builder.flushInterval;
        this.enabled = builder.enabled;
        this.timeout = builder.timeout;
        this.maxRetries = builder.maxRetries;

        // Validate API key
        if (this.apiKey != null && !this.apiKey.startsWith("ym_")) {
            logger.warn("TokenWatcher API key should start with 'ym_'. Monitoring may not work correctly.");
        }
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getContext() {
        return context;
    }

    public String getUserIdentifier() {
        return userIdentifier;
    }

    public int getBufferSize() {
        return bufferSize;
    }

    public int getFlushInterval() {
        return flushInterval;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getTimeout() {
        return timeout;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public String getEventsEndpoint() {
        return baseUrl + "/api/v1/events/batch";
    }

    @Override
    public String toString() {
        return "TokenWatcherConfig{" +
                "apiKey='********'" +
                ", baseUrl='" + baseUrl + '\'' +
                ", context='" + context + '\'' +
                ", enabled=" + enabled +
                '}';
    }

    /**
     * Creates a new builder for TokenWatcherConfig.
     */
    public static Builder builder(String apiKey) {
        return new Builder(apiKey);
    }

    /**
     * Builder for TokenWatcherConfig.
     */
    public static class Builder {
        private final String apiKey;
        private String baseUrl;
        private String context;
        private String userIdentifier;
        private int bufferSize = DEFAULT_BUFFER_SIZE;
        private int flushInterval = DEFAULT_FLUSH_INTERVAL;
        private boolean enabled = true;
        private int timeout = DEFAULT_TIMEOUT;
        private int maxRetries = DEFAULT_MAX_RETRIES;

        private Builder(String apiKey) {
            this.apiKey = apiKey;
        }

        /**
         * Sets the base URL for the TokenWatcher backend.
         * Defaults to https://api.token-watcher.com or TOKENWATCHER_BASE_URL env var.
         */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /**
         * Sets the context tag for events (e.g., "production/chatbot").
         * Defaults to TOKENWATCHER_CONTEXT env var.
         */
        public Builder context(String context) {
            this.context = context;
            return this;
        }

        /**
         * Sets the user identifier to associate with events.
         */
        public Builder userIdentifier(String userIdentifier) {
            this.userIdentifier = userIdentifier;
            return this;
        }

        /**
         * Sets the maximum number of events to buffer before auto-flush.
         * Default: 100
         */
        public Builder bufferSize(int bufferSize) {
            this.bufferSize = bufferSize;
            return this;
        }

        /**
         * Sets the interval in seconds between auto-flush.
         * Default: 10
         */
        public Builder flushInterval(int flushInterval) {
            this.flushInterval = flushInterval;
            return this;
        }

        /**
         * Sets whether monitoring is enabled.
         * Default: true
         */
        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        /**
         * Sets the HTTP request timeout in milliseconds.
         * Default: 5000
         */
        public Builder timeout(int timeout) {
            this.timeout = timeout;
            return this;
        }

        /**
         * Sets the maximum number of retry attempts for failed requests.
         * Default: 3
         */
        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        /**
         * Builds the TokenWatcherConfig instance.
         */
        public TokenWatcherConfig build() {
            return new TokenWatcherConfig(this);
        }
    }
}
