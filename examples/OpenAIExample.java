package examples;

import com.tokenwatcher.TokenWatcherConfig;
import com.tokenwatcher.MonitoredOpenAI;

/**
 * Example showing how to use TokenWatcher with OpenAI.
 *
 * This example assumes you're using the theokanning/openai-java library:
 * https://github.com/TheoKanning/openai-java
 */
public class OpenAIExample {

    public static void main(String[] args) {
        // Create your OpenAI client
        // OpenAiService client = new OpenAiService("sk-...");

        // Configure TokenWatcher
        TokenWatcherConfig config = TokenWatcherConfig.builder("ym_your_monitoring_key")
                .context("examples/openai")           // Optional: tag events
                .userIdentifier("demo-user")           // Optional: associate with user
                .bufferSize(50)                        // Optional: flush after 50 events
                .flushInterval(5)                      // Optional: flush every 5 seconds
                .build();

        // Wrap your client with monitoring
        // OpenAiService monitored = MonitoredOpenAI.wrap(client, config);

        // Use OpenAI exactly as before - monitoring happens automatically!
        /*
        CompletionRequest request = CompletionRequest.builder()
                .model("gpt-4")
                .prompt("Explain quantum computing in simple terms")
                .maxTokens(100)
                .build();

        CompletionResult result = monitored.createCompletion(request);
        System.out.println(result.getChoices().get(0).getText());
        */

        System.out.println("OpenAI example (uncomment code after adding OpenAI dependency)");
    }
}
