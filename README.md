# TokenWatcher Java SDK

Monitor your LLM API calls with zero code changes. Simply wrap your OpenAI or Anthropic client and get instant observability into tokens, costs, latency, and errors.

## Installation

### Maven

```xml
<dependency>
    <groupId>com.tokenwatcher</groupId>
    <artifactId>tokenwatcher-java</artifactId>
    <version>0.1.0</version>
</dependency>
```

### Gradle

```gradle
implementation 'com.tokenwatcher:tokenwatcher-java:0.1.0'
```

## Quick Start

### OpenAI

```java
import com.tokenwatcher.TokenWatcherConfig;
import com.tokenwatcher.MonitoredOpenAI;
import com.theokanning.openai.service.OpenAiService;
import com.theokanning.openai.completion.CompletionRequest;

// Create your OpenAI client
OpenAiService client = new OpenAiService("sk-...");

// Configure TokenWatcher
TokenWatcherConfig config = TokenWatcherConfig.builder("ym_your_monitoring_key")
    .build();

// Wrap your client (that's it!)
OpenAiService monitored = MonitoredOpenAI.wrap(client, config);

// Use OpenAI exactly as before
CompletionRequest request = CompletionRequest.builder()
    .model("gpt-4")
    .prompt("Hello!")
    .build();
monitored.createCompletion(request);
```

### Anthropic

```java
import com.tokenwatcher.TokenWatcherConfig;
import com.tokenwatcher.MonitoredAnthropic;

// Create your Anthropic client
Anthropic client = Anthropic.builder()
    .apiKey("sk-ant-...")
    .build();

// Configure TokenWatcher
TokenWatcherConfig config = TokenWatcherConfig.builder("ym_your_monitoring_key")
    .build();

// Wrap your client
Anthropic monitored = MonitoredAnthropic.wrap(client, config);

// Use Anthropic exactly as before
MessageRequest request = MessageRequest.builder()
    .model("claude-3-5-sonnet-20241022")
    .maxTokens(1024)
    .addMessage(Message.builder()
        .role("user")
        .content("Hello!")
        .build())
    .build();
monitored.messages().create(request);
```

## Configuration

```java
TokenWatcherConfig config = TokenWatcherConfig.builder("ym_your_key")
    .baseUrl("https://api.token-watcher.com")  // Optional: Custom backend URL
    .context("production/chatbot")              // Optional: Tag events with context
    .userIdentifier("user-123")                 // Optional: Associate with a user
    .bufferSize(100)                            // Optional: Max events before auto-flush (default: 100)
    .flushInterval(10)                          // Optional: Seconds between auto-flush (default: 10)
    .enabled(true)                              // Optional: Disable monitoring (default: true)
    .timeout(5000)                              // Optional: HTTP timeout in ms (default: 5000)
    .maxRetries(3)                              // Optional: Max retry attempts (default: 3)
    .build();
```

## Features

- **Zero Code Changes**: Drop-in wrapper for OpenAI and Anthropic clients
- **Automatic Monitoring**: Captures tokens, latency, costs, and errors
- **Auto-Context Detection**: Automatically detects calling class and method for better observability
- **Buffered & Async**: Events are buffered and sent in background, no performance impact
- **Silent Failures**: If monitoring fails, your LLM calls continue uninterrupted
- **Multi-tenant**: Each API key is isolated to your account
- **Type Safe**: Full type safety with generics

## How It Works

The SDK uses dynamic proxies to wrap your LLM client and intercept API calls to extract:
- Provider and model used
- Input and output token counts
- Request latency
- Success/error status
- Error details (if any)
- **Calling context** (automatically detects class and method name)

Events are buffered and sent to your TokenWatcher backend in batches, ensuring minimal overhead.

### Automatic Context Detection

When you don't provide an explicit `context` parameter, the SDK automatically detects the calling class and method:

```java
// In com.myapp.ChatBot
public void handleUserMessage(String message) {
    TokenWatcherConfig config = TokenWatcherConfig.builder("ym_key").build();
    OpenAiService monitored = MonitoredOpenAI.wrap(client, config);
    monitored.createCompletion(request);
    // Context will be auto-set to: "com.myapp.ChatBot.handleUserMessage"
}
```

This provides automatic code-level observability without any manual tagging! You can still override this by providing your own `context` parameter.

## Requirements

- Java 11 or higher
- OpenAI Java SDK (optional, for OpenAI support)
- Anthropic Java SDK (optional, for Anthropic support)

## Environment Variables

You can configure the SDK using environment variables:

```bash
export TOKENWATCHER_API_KEY=ym_your_key
export TOKENWATCHER_BASE_URL=https://api.token-watcher.com
export TOKENWATCHER_CONTEXT=production
```

Then use without explicit configuration:

```java
String apiKey = System.getenv("TOKENWATCHER_API_KEY");
TokenWatcherConfig config = TokenWatcherConfig.builder(apiKey).build();
```

## Advanced Usage

### Custom Metadata

Attach custom metadata to all events:

```java
Map<String, Object> metadata = new HashMap<>();
metadata.put("version", "1.0.0");
metadata.put("environment", "production");

OpenAiService monitored = MonitoredOpenAI.wrap(client, config, metadata);
```

### Manual Flushing

Events are automatically flushed, but you can manually flush if needed:

```java
MonitoredOpenAI monitor = new MonitoredOpenAI(client, config);
// ... make some API calls ...
monitor.flush();
```

### Graceful Shutdown

Ensure all events are sent before shutdown:

```java
MonitoredOpenAI monitor = new MonitoredOpenAI(client, config);
// ... make API calls ...
monitor.shutdown();  // Flushes remaining events
```

Or use a shutdown hook:

```java
MonitoredOpenAI monitor = new MonitoredOpenAI(client, config);
Runtime.getRuntime().addShutdownHook(new Thread(monitor::shutdown));
```

## Logging

The SDK uses SLF4J for logging. Configure your logging framework to see debug information:

```properties
# logback.xml or log4j.properties
com.tokenwatcher=DEBUG
```

## Support

- Documentation: https://docs.token-watcher.com
- Issues: https://github.com/tokenwatcher/tokenwatcher-java/issues
- Email: hello@token-watcher.com

## License

MIT License - see LICENSE file for details.
