package examples;

import com.tokenwatcher.TokenWatcherConfig;
import com.tokenwatcher.MonitoredOpenAI;

/**
 * Example showing automatic context detection.
 *
 * When you don't provide an explicit context, TokenWatcher automatically
 * detects the calling class and method name for better observability.
 */
public class AutoContextExample {

    public static void main(String[] args) {
        // Configure without explicit context
        TokenWatcherConfig config = TokenWatcherConfig.builder("ym_your_monitoring_key")
                .build();  // No .context() specified!

        // Create monitored client
        // OpenAiService client = new OpenAiService("sk-...");
        // OpenAiService monitored = MonitoredOpenAI.wrap(client, config);

        // Make calls from different methods
        generateGreeting();
        analyzeText();

        System.out.println("Auto-context example");
        System.out.println("Events will be tagged with context like:");
        System.out.println("  - examples.AutoContextExample.generateGreeting");
        System.out.println("  - examples.AutoContextExample.analyzeText");
    }

    private static void generateGreeting() {
        // When this method calls the LLM, context will be:
        // "examples.AutoContextExample.generateGreeting"

        System.out.println("Generating greeting...");
        // monitored.createCompletion(...);
    }

    private static void analyzeText() {
        // When this method calls the LLM, context will be:
        // "examples.AutoContextExample.analyzeText"

        System.out.println("Analyzing text...");
        // monitored.createCompletion(...);
    }
}
