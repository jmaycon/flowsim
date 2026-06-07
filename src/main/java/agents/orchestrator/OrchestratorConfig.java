package agents.orchestrator;

import agents.ConsolePrinterConfig;
import io.modelcontextprotocol.client.McpAsyncClient;
import io.modelcontextprotocol.client.McpClient;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.mcp.AsyncMcpToolCallbackProvider;
import org.springframework.ai.mcp.client.common.autoconfigure.properties.McpStreamableHttpClientProperties;
import org.springframework.ai.mcp.client.webflux.transport.WebClientStreamableHttpTransport;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.stream;

@Slf4j
@Profile("orchestrator")
@Configuration
@Import(ConsolePrinterConfig.class)
@EnableConfigurationProperties(McpStreamableHttpClientProperties.class)
public class OrchestratorConfig {

	@Bean(name = "taskExecutor")
	public org.springframework.core.task.TaskExecutor taskExecutor() {
		org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor executor = new org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor();
		executor.setCorePoolSize(5);
		executor.setMaxPoolSize(10);
		executor.setQueueCapacity(25);
		executor.setThreadNamePrefix("orchestrator-async-");
		executor.initialize();
		return executor;
	}

	@Bean
	Advisor rotatingMemoryAdvisor(Memory memory) {
		return MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().maxMessages(100)
						.chatMemoryRepository(memory)
				.build()).build();
	}

	@Bean
	public List<McpAsyncClient> mcpAsyncClients(SafeAsyncMcpToolCallbackProvider provider) {
		return provider.getMcpClients();
	}

	@Bean
	public SafeAsyncMcpToolCallbackProvider mcpProvider(McpStreamableHttpClientProperties mcpAsyncClients) {
		return new SafeAsyncMcpToolCallbackProvider(mcpAsyncClients);
	}

	@Bean
	ChatClient chatClient(ChatClient.Builder builder, ObjectProvider<ToolCallback> locals,
			ApplicationEventPublisher eventPublisher, Memory memory) {
		var all = new ArrayList<ToolCallback>();

		// Wrap and register local tools
		locals.orderedStream().forEach(tool -> all.add(new FlowTrackingToolCallback(tool, eventPublisher)));

		// We DO NOT eagerly load remote MCP tools on the base chatClient bean at
		// startup
		// to avoid depending on MCP servers being online.
		// Instead, they are resolved dynamically per-request in OrchestrationService.

		return builder.defaultAdvisors(rotatingMemoryAdvisor(memory))
				.defaultTools(tools -> tools.callbacks(all.toArray(new ToolCallback[0]))).build();
	}

	@Slf4j
	public static class SafeAsyncMcpToolCallbackProvider implements ToolCallbackProvider, DisposableBean {

		// Store configuration state, but DO NOT store the client instance yet.
		private static class McpClientHolder {
			private final String name;
			private final String url;
			@Setter
			private volatile McpAsyncClient client;

			public McpClientHolder(String name, String url) {
				this.name = name;
				this.url = url;
			}

			public String name() {
				return name;
			}
			public String url() {
				return url;
			}
			public McpAsyncClient client() {
				return client;
			}
		}

		private final List<McpClientHolder> holders = new ArrayList<>();
		private final java.util.concurrent.ScheduledExecutorService scheduler;

		// Track by name instead of client instance
		private final java.util.Set<String> initializingClients = java.util.concurrent.ConcurrentHashMap.newKeySet();
		private volatile ToolCallback[] cachedCallbacks = null;

		public SafeAsyncMcpToolCallbackProvider(McpStreamableHttpClientProperties properties) {
			var connections = properties.getConnections();
			for (var entry : connections.entrySet()) {
				String name = entry.getKey();
				String url = entry.getValue().url();
				log.info("Configuring MCP Client for {} at URL {}", name, url);

				// Add holder with a null client initially
				holders.add(new McpClientHolder(name, url));
			}

			this.scheduler = java.util.concurrent.Executors.newSingleThreadScheduledExecutor(runnable -> {
				Thread thread = new Thread(runnable, "mcp-client-initializer");
				thread.setDaemon(true);
				return thread;
			});

			this.scheduler.scheduleWithFixedDelay(this::checkAndInitializeClients, 0, 5,
					java.util.concurrent.TimeUnit.SECONDS);
		}

		public List<McpAsyncClient> getMcpClients() {
			return holders.stream().map(McpClientHolder::client).filter(java.util.Objects::nonNull).toList();
		}

		private void checkAndInitializeClients() {
			for (McpClientHolder holder : holders) {
				if (holder.client() != null && holder.client().isInitialized()) {
					continue; // Already successfully connected
				}

				// Check HTTP health, NOT just TCP port
				if (isServerHealthy(holder.url())) {
					if (initializingClients.add(holder.name())) {
						log.info("Background thread: Server {} is healthy. Attempting to initialize MCP client...",
								holder.name());

						// CREATE FRESH TRANSPORT AND CLIENT HERE
						var transport = WebClientStreamableHttpTransport.builder(WebClient.builder())
								.endpoint(holder.url()).build();
						var newClient = McpClient.async(transport).build();

						newClient.initialize().subscribe(v -> {
							log.info("Background thread: Successfully lazy initialized MCP client connection for {}",
									holder.name());
							holder.setClient(newClient); // Save the working client
							initializingClients.remove(holder.name());

							/*
							 * synchronized (this) { var provider = AsyncMcpToolCallbackProvider.builder()
							 * .mcpClients(newClient).build(); cachedCallbacks =
							 * provider.getToolCallbacks();; }
							 */
							// getToolCallbacks(); // Eagerly fetch tool callbacks
						}, e -> {
							log.warn("Background thread: Failed to lazy initialize MCP client connection for {}: {}",
									holder.name(), e.getMessage(), e);
							initializingClients.remove(holder.name());
							// We DO NOT save the client here. The next tick will build a fresh transport.
						});
					}
				}
			}
		}

		// Safely verify the Spring Boot application has finished loading routes
		private boolean isServerHealthy(String urlStr) {
			try {
				String healthUrl = urlStr.replace("/mcp", "/actuator/health");
				HttpURLConnection conn = (HttpURLConnection) new URL(healthUrl).openConnection();
				conn.setRequestMethod("GET");
				conn.setConnectTimeout(1000);
				conn.setReadTimeout(1000);
				return conn.getResponseCode() == 200;
			} catch (Exception e) {
				return false;
			}
		}

		@Override
		public @NullMarked ToolCallback[] getToolCallbacks() {
			if (cachedCallbacks != null) {
				return cachedCallbacks;
			}
			synchronized (this) {
				if (cachedCallbacks != null) {
					return cachedCallbacks;
				}

				List<McpAsyncClient> initializedClients = getMcpClients().stream().filter(McpAsyncClient::isInitialized)
						.toList();

				if (initializedClients.isEmpty()) {
					return new ToolCallback[0];
				}
				try {
					AsyncMcpToolCallbackProvider provider = AsyncMcpToolCallbackProvider.builder()
							.mcpClients(initializedClients).build();
					cachedCallbacks = provider.getToolCallbacks();
					if (cachedCallbacks != null && cachedCallbacks.length > 0) {
						log.info("Registered MCP tools: {}",
								stream(cachedCallbacks).map(t -> t.getToolDefinition().name())
										.collect(java.util.stream.Collectors.joining(", ")));
					}
					return cachedCallbacks;
				} catch (Exception e) {
					log.warn("Failed to retrieve tools from initialized MCP clients: {}", e.getMessage());
					return new ToolCallback[0];
				}
			}
		}

		@Override
		public void destroy() {
			log.info("Shutting down MCP client initializer background scheduler...");
			scheduler.shutdown();
		}
	}
}
