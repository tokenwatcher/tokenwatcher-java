package com.tokenwatcher;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/**
 * Handles sending events to TokenWatcher backend with retry logic.
 */
public class EventSender {
    private static final Logger logger = LoggerFactory.getLogger(EventSender.class);
    private static final String USER_AGENT = "tokenwatcher-java/0.1.0";

    private final TokenWatcherConfig config;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public EventSender(TokenWatcherConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(config.getTimeout()))
                .build();

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * Sends a batch of events to the backend.
     *
     * @param events List of events to send
     * @return true if successful, false otherwise
     */
    public boolean sendBatch(List<Event> events) {
        if (!config.isEnabled()) {
            logger.debug("Monitoring disabled, skipping batch send");
            return true;
        }

        if (events == null || events.isEmpty()) {
            logger.debug("No events to send");
            return true;
        }

        logger.debug("Sending batch of {} events", events.size());

        for (int attempt = 1; attempt <= config.getMaxRetries(); attempt++) {
            try {
                String jsonBody = objectMapper.writeValueAsString(events);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(config.getEventsEndpoint()))
                        .header("X-Monitor-Key", config.getApiKey())
                        .header("Content-Type", "application/json")
                        .header("User-Agent", USER_AGENT)
                        .timeout(Duration.ofMillis(config.getTimeout()))
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 202) {
                    logger.debug("Batch sent successfully: {}", response.body());
                    return true;
                } else if (response.statusCode() == 400) {
                    logger.warn("Batch rejected (validation error): {}", response.body());
                    return false;
                } else if (response.statusCode() == 401) {
                    logger.error("Authentication failed - check your API key");
                    return false;
                } else {
                    logger.warn("Unexpected status code {}: {}", response.statusCode(), response.body());
                }

            } catch (IOException e) {
                if (e.getMessage() != null && e.getMessage().contains("timed out")) {
                    logger.warn("Request timeout (attempt {}/{})", attempt, config.getMaxRetries());
                } else {
                    logger.warn("Connection error (attempt {}/{}): {}", attempt, config.getMaxRetries(), e.getMessage());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Request interrupted: {}", e.getMessage());
                return false;
            } catch (Exception e) {
                logger.error("Unexpected error sending batch: {}", e.getMessage(), e);
                return false;
            }

            // Exponential backoff before retry
            if (attempt < config.getMaxRetries()) {
                int backoffTime = (int) Math.pow(2, attempt - 1); // 1s, 2s, 4s
                logger.debug("Retrying in {}s...", backoffTime);
                try {
                    Thread.sleep(backoffTime * 1000L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
        }

        logger.warn("Failed to send batch after {} attempts", config.getMaxRetries());
        return false;
    }

    /**
     * Closes the HTTP client (releases resources).
     */
    public void close() {
        // HttpClient doesn't need explicit closing in Java 11+
        // But this method is here for API compatibility
    }
}
