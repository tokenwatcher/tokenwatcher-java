# TokenWatcher Java SDK - Quick Start Guide

This guide will help you get started with the TokenWatcher Java SDK in 5 minutes.

## Installation

Add the dependency to your project:

**Maven:**
```xml
<dependency>
    <groupId>com.tokenwatcher</groupId>
    <artifactId>tokenwatcher-java</artifactId>
    <version>0.1.0</version>
</dependency>
```

**Gradle:**
```gradle
implementation 'com.tokenwatcher:tokenwatcher-java:0.1.0'
```

## Basic Usage

### 1. Get Your API Key

Get your TokenWatcher API key from https://token-watcher.com (it will start with `ym_`)

### 2. Wrap Your LLM Client

```java
import com.tokenwatcher.TokenWatcherConfig;
import com.tokenwatcher.MonitoredOpenAI;

// Your existing OpenAI code
OpenAiService client = new OpenAiService("sk-...");

// Add these two lines
TokenWatcherConfig config = TokenWatcherConfig.builder("ym_your_key").build();
OpenAiService monitored = MonitoredOpenAI.wrap(client, config);

// Use 'monitored' instead of 'client' - that's it!
monitored.createCompletion(request);
```

### 3. View Your Metrics

Go to your TokenWatcher dashboard to see:
- Token usage by model
- API call latency
- Cost tracking
- Error rates
- Automatic context detection

## Advanced Configuration

```java
TokenWatcherConfig config = TokenWatcherConfig.builder("ym_your_key")
    .context("production/chatbot")    // Tag events
    .userIdentifier("user-123")       // Track by user
    .bufferSize(100)                  // Buffer size
    .flushInterval(10)                // Flush every 10s
    .build();
```

## Automatic Context Detection

The SDK automatically detects which class and method called the LLM:

```java
public class ChatBot {
    public void handleMessage(String message) {
        // Context is automatically set to: "com.myapp.ChatBot.handleMessage"
        monitored.createCompletion(request);
    }
}
```

No manual tagging required!

## Environment Variables

Set up once:

```bash
export TOKENWATCHER_API_KEY=ym_your_key
export TOKENWATCHER_CONTEXT=production
```

Then use in code:

```java
String apiKey = System.getenv("TOKENWATCHER_API_KEY");
TokenWatcherConfig config = TokenWatcherConfig.builder(apiKey).build();
```

## Examples

Check the `examples/` directory for complete working examples:
- `OpenAIExample.java` - OpenAI integration
- `AnthropicExample.java` - Anthropic Claude integration
- `AutoContextExample.java` - Automatic context detection

## What Gets Monitored?

For each LLM API call, TokenWatcher captures:
- Provider (OpenAI, Anthropic, etc.)
- Model name
- Input tokens
- Output tokens
- Latency in milliseconds
- Success/failure status
- Error details (if failed)
- Context (auto-detected or manual)

## Performance Impact

- Events are buffered in memory
- Sent asynchronously in batches
- Failures are silent (won't break your app)
- Minimal overhead (~1-2ms per call)

## Need Help?

- Full documentation: README.md
- Publishing guide: PUBLISHING.md
- Architecture details: CLAUDE.md
- Email: hello@token-watcher.com
- Issues: https://github.com/tokenwatcher/tokenwatcher-java/issues

## Next Steps

1. Try the examples in the `examples/` directory
2. Add custom metadata for richer insights
3. Set up monitoring alerts in your dashboard
4. Explore the API at https://docs.token-watcher.com
