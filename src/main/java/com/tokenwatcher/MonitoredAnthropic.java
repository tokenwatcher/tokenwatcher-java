package com.tokenwatcher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;

/**
 * Wrapper for Anthropic client that automatically monitors API calls.
 *
 * This uses dynamic proxy pattern to wrap any Anthropic client implementation.
 *
 * Example usage:
 * <pre>
 * Anthropic client = Anthropic.builder()
 *     .apiKey("your-anthropic-key")
 *     .build();
 * TokenWatcherConfig config = TokenWatcherConfig.builder("ym_your_key").build();
 * Anthropic monitored = MonitoredAnthropic.wrap(client, config);
 *
 * // Use the monitored client exactly as before
 * MessageRequest request = MessageRequest.builder()
 *     .model("claude-3-5-sonnet-20241022")
 *     .maxTokens(1024)
 *     .addMessage(Message.builder()
 *         .role("user")
 *         .content("Hello!")
 *         .build())
 *     .build();
 * monitored.messages().create(request);
 * </pre>
 */
public class MonitoredAnthropic extends BaseMonitoredClient {
    private static final Logger logger = LoggerFactory.getLogger(MonitoredAnthropic.class);
    private static final String PROVIDER = "anthropic";

    private final Object wrappedClient;

    private MonitoredAnthropic(Object client, TokenWatcherConfig config, Map<String, Object> metadata) {
        super(config, metadata);
        this.wrappedClient = client;
    }

    /**
     * Wraps an Anthropic client with monitoring.
     *
     * @param client The Anthropic client to wrap
     * @param config TokenWatcher configuration
     * @param <T> The type of the client
     * @return A monitored version of the client
     */
    @SuppressWarnings("unchecked")
    public static <T> T wrap(T client, TokenWatcherConfig config) {
        return wrap(client, config, null);
    }

    /**
     * Wraps an Anthropic client with monitoring and metadata.
     *
     * @param client The Anthropic client to wrap
     * @param config TokenWatcher configuration
     * @param metadata Optional metadata to attach to all events
     * @param <T> The type of the client
     * @return A monitored version of the client
     */
    @SuppressWarnings("unchecked")
    public static <T> T wrap(T client, TokenWatcherConfig config, Map<String, Object> metadata) {
        MonitoredAnthropic monitor = new MonitoredAnthropic(client, config, metadata);

        return (T) Proxy.newProxyInstance(
                client.getClass().getClassLoader(),
                client.getClass().getInterfaces(),
                new MonitoringInvocationHandler(monitor, client, PROVIDER)
        );
    }

    /**
     * InvocationHandler that intercepts method calls to monitor them.
     */
    private static class MonitoringInvocationHandler implements InvocationHandler {
        private final MonitoredAnthropic monitor;
        private final Object target;
        private final String provider;

        MonitoringInvocationHandler(MonitoredAnthropic monitor, Object target, String provider) {
            this.monitor = monitor;
            this.target = target;
            this.provider = provider;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            // Only monitor methods that look like API calls
            if (!shouldMonitor(method)) {
                return method.invoke(target, args);
            }

            long startTime = System.currentTimeMillis();
            String model = extractModel(args);
            String context = monitor.getContext();

            try {
                // Call the original method
                Object result = method.invoke(target, args);

                // Calculate latency
                long latencyMs = System.currentTimeMillis() - startTime;

                // Extract token usage from result (Anthropic uses inputTokens/outputTokens)
                Integer inputTokens = extractInputTokens(result);
                Integer outputTokens = extractOutputTokens(result);

                // Create and buffer the event
                Event event = monitor.createSuccessEvent(
                        provider,
                        model != null ? model : "unknown",
                        inputTokens,
                        outputTokens,
                        latencyMs,
                        context
                );
                monitor.buffer.addEvent(event);

                return result;

            } catch (Exception e) {
                // Calculate latency even for errors
                long latencyMs = System.currentTimeMillis() - startTime;

                // Create error event
                Event event = monitor.createErrorEvent(
                        provider,
                        model != null ? model : "unknown",
                        latencyMs,
                        e.getCause() != null ? e.getCause() : e,
                        context
                );
                monitor.buffer.addEvent(event);

                // Re-throw the original exception
                throw e.getCause() != null ? e.getCause() : e;
            }
        }

        /**
         * Determines if a method should be monitored.
         */
        private boolean shouldMonitor(Method method) {
            String name = method.getName();
            return name.contains("create") || name.contains("message") ||
                   name.contains("complete") || name.contains("stream");
        }

        /**
         * Attempts to extract the model name from method arguments.
         */
        private String extractModel(Object[] args) {
            if (args == null || args.length == 0) {
                return null;
            }

            // Try to find a request object and extract model field
            for (Object arg : args) {
                if (arg != null) {
                    try {
                        Method getModel = arg.getClass().getMethod("getModel");
                        Object model = getModel.invoke(arg);
                        if (model != null) {
                            return model.toString();
                        }
                    } catch (Exception ignored) {
                        // Try "model" field directly
                        try {
                            Method model = arg.getClass().getMethod("model");
                            Object modelObj = model.invoke(arg);
                            if (modelObj != null) {
                                return modelObj.toString();
                            }
                        } catch (Exception ignored2) {
                            // No model field, continue
                        }
                    }
                }
            }

            return null;
        }

        /**
         * Attempts to extract input token count from the result.
         */
        private Integer extractInputTokens(Object result) {
            return extractTokenCount(result, "getInputTokens", "inputTokens");
        }

        /**
         * Attempts to extract output token count from the result.
         */
        private Integer extractOutputTokens(Object result) {
            return extractTokenCount(result, "getOutputTokens", "outputTokens");
        }

        /**
         * Generic method to extract token counts using reflection.
         */
        private Integer extractTokenCount(Object result, String... methodNames) {
            if (result == null) {
                return null;
            }

            try {
                // Try to get usage object first
                Method getUsage = result.getClass().getMethod("getUsage");
                Object usage = getUsage.invoke(result);

                if (usage != null) {
                    for (String methodName : methodNames) {
                        try {
                            Method getTokens = usage.getClass().getMethod(methodName);
                            Object tokens = getTokens.invoke(usage);
                            if (tokens instanceof Number) {
                                return ((Number) tokens).intValue();
                            }
                        } catch (Exception ignored) {
                            // Try next method name
                        }
                    }
                }

                // Also try directly on the result object
                for (String methodName : methodNames) {
                    try {
                        Method getTokens = result.getClass().getMethod(methodName);
                        Object tokens = getTokens.invoke(result);
                        if (tokens instanceof Number) {
                            return ((Number) tokens).intValue();
                        }
                    } catch (Exception ignored) {
                        // Try next method name
                    }
                }
            } catch (Exception ignored) {
                // Couldn't extract token count
            }

            return null;
        }
    }
}
