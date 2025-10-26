package examples;

import com.tokenwatcher.TokenWatcherConfig;
import com.tokenwatcher.MonitoredAnthropic;

import java.util.HashMap;
import java.util.Map;

/**
 * Example showing how to use TokenWatcher with Anthropic Claude.
 *
 * This example shows the pattern - adapt for your specific Anthropic client library.
 */
public class AnthropicExample {

    public static void main(String[] args) {
        // Create your Anthropic client
        // Anthropic client = Anthropic.builder()
        //     .apiKey("sk-ant-...")
        //     .build();

        // Optional: Add custom metadata to all events
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("version", "1.0.0");
        metadata.put("environment", "development");

        // Configure TokenWatcher
        TokenWatcherConfig config = TokenWatcherConfig.builder("ym_your_monitoring_key")
                .context("examples/anthropic")
                .build();

        // Wrap your client with monitoring
        // Anthropic monitored = MonitoredAnthropic.wrap(client, config, metadata);

        // Use Anthropic exactly as before - monitoring happens automatically!
        /*
        MessageRequest request = MessageRequest.builder()
                .model("claude-3-5-sonnet-20241022")
                .maxTokens(1024)
                .addMessage(Message.builder()
                        .role("user")
                        .content("What are the key principles of good API design?")
                        .build())
                .build();

        MessageResponse response = monitored.messages().create(request);
        System.out.println(response.getContent().get(0).getText());
        */

        System.out.println("Anthropic example (uncomment code after adding Anthropic dependency)");
    }
}
