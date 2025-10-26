package com.tokenwatcher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility functions for TokenWatcher SDK.
 */
public class Utils {
    private static final Logger logger = LoggerFactory.getLogger(Utils.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Extracts the error type from an exception.
     */
    public static String extractErrorType(Throwable exception) {
        return exception.getClass().getSimpleName();
    }

    /**
     * Extracts and truncates the error message from an exception.
     * Truncates to 1000 characters if needed.
     */
    public static String extractErrorMessage(Throwable exception) {
        String message = exception.getMessage();
        if (message == null) {
            message = exception.getClass().getName();
        }
        if (message.length() > 1000) {
            message = message.substring(0, 997) + "...";
        }
        return message;
    }

    /**
     * Sanitizes metadata to ensure it's JSON-serializable.
     */
    public static Map<String, Object> sanitizeMetadata(Map<String, Object> metadata) {
        if (metadata == null) {
            return null;
        }

        try {
            // Test if it's serializable
            objectMapper.writeValueAsString(metadata);
            return metadata;
        } catch (JsonProcessingException e) {
            logger.warn("Metadata is not JSON-serializable: {}", e.getMessage());
            // Convert to string representation
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("_raw", metadata.toString());
            return fallback;
        }
    }

    /**
     * Automatically detects the calling module and function from the call stack.
     * Returns the first frame that is NOT from the tokenwatcher package.
     *
     * @return Calling context string (e.g., "com.myapp.ChatBot.handleMessage") or null
     */
    public static String getCallerContext() {
        try {
            StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();

            // Skip first few frames: getStackTrace(), this method, caller, and wrapper internals
            for (int i = 4; i < stackTrace.length; i++) {
                StackTraceElement element = stackTrace[i];
                String className = element.getClassName();

                // Skip tokenwatcher package frames
                if (!className.startsWith("com.tokenwatcher")) {
                    String methodName = element.getMethodName();
                    String context = className + "." + methodName;

                    // Truncate if too long (backend limit is 255 chars)
                    if (context.length() > 200) {
                        context = context.substring(0, 197) + "...";
                    }

                    logger.debug("Auto-detected context: {}", context);
                    return context;
                }
            }

            // If we couldn't find a caller outside tokenwatcher
            logger.debug("Could not auto-detect caller context");
            return null;

        } catch (Exception e) {
            logger.warn("Error auto-detecting caller context: {}", e.getMessage());
            return null;
        }
    }
}
