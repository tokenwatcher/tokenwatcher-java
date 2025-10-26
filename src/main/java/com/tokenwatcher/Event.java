package com.tokenwatcher;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.Map;

/**
 * Represents a monitoring event for an LLM API call.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Event {
    @JsonProperty("timestamp")
    private String timestamp;

    @JsonProperty("provider")
    private String provider;

    @JsonProperty("model")
    private String model;

    @JsonProperty("inputTokens")
    private Integer inputTokens;

    @JsonProperty("outputTokens")
    private Integer outputTokens;

    @JsonProperty("latencyMs")
    private Long latencyMs;

    @JsonProperty("success")
    private Boolean success;

    @JsonProperty("errorMessage")
    private String errorMessage;

    @JsonProperty("errorType")
    private String errorType;

    @JsonProperty("context")
    private String context;

    @JsonProperty("userIdentifier")
    private String userIdentifier;

    @JsonProperty("metadata")
    private Map<String, Object> metadata;

    private Event() {
        // For Jackson deserialization
    }

    private Event(Builder builder) {
        this.timestamp = builder.timestamp;
        this.provider = builder.provider;
        this.model = builder.model;
        this.inputTokens = builder.inputTokens;
        this.outputTokens = builder.outputTokens;
        this.latencyMs = builder.latencyMs;
        this.success = builder.success;
        this.errorMessage = builder.errorMessage;
        this.errorType = builder.errorType;
        this.context = builder.context;
        this.userIdentifier = builder.userIdentifier;
        this.metadata = builder.metadata;
    }

    // Getters
    public String getTimestamp() { return timestamp; }
    public String getProvider() { return provider; }
    public String getModel() { return model; }
    public Integer getInputTokens() { return inputTokens; }
    public Integer getOutputTokens() { return outputTokens; }
    public Long getLatencyMs() { return latencyMs; }
    public Boolean getSuccess() { return success; }
    public String getErrorMessage() { return errorMessage; }
    public String getErrorType() { return errorType; }
    public String getContext() { return context; }
    public String getUserIdentifier() { return userIdentifier; }
    public Map<String, Object> getMetadata() { return metadata; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String timestamp = Instant.now().toString();
        private String provider;
        private String model;
        private Integer inputTokens;
        private Integer outputTokens;
        private Long latencyMs;
        private Boolean success;
        private String errorMessage;
        private String errorType;
        private String context;
        private String userIdentifier;
        private Map<String, Object> metadata;

        public Builder timestamp(String timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder provider(String provider) {
            this.provider = provider;
            return this;
        }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder inputTokens(Integer inputTokens) {
            this.inputTokens = inputTokens;
            return this;
        }

        public Builder outputTokens(Integer outputTokens) {
            this.outputTokens = outputTokens;
            return this;
        }

        public Builder latencyMs(Long latencyMs) {
            this.latencyMs = latencyMs;
            return this;
        }

        public Builder success(Boolean success) {
            this.success = success;
            return this;
        }

        public Builder errorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }

        public Builder errorType(String errorType) {
            this.errorType = errorType;
            return this;
        }

        public Builder context(String context) {
            this.context = context;
            return this;
        }

        public Builder userIdentifier(String userIdentifier) {
            this.userIdentifier = userIdentifier;
            return this;
        }

        public Builder metadata(Map<String, Object> metadata) {
            this.metadata = metadata;
            return this;
        }

        public Event build() {
            return new Event(this);
        }
    }
}
