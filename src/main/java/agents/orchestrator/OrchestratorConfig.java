package agents.orchestrator;

import agents.ConsolePrinterConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.mcp.AsyncMcpToolCallbackProvider;
import org.springframework.ai.mcp.AsyncMcpToolCallback;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpAsyncClient;
import org.springframework.ai.mcp.client.webflux.transport.WebClientStreamableHttpTransport;
import org.springframework.ai.mcp.client.common.autoconfigure.properties.McpStreamableHttpClientProperties;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.web.reactive.function.client.WebClient;
import io.modelcontextprotocol.spec.McpSchema.Tool;

import java.util.ArrayList;
import java.util.List;
import java.time.Duration;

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
	Advisor rotatingMemoryAdvisor() {
		return MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().maxMessages(100).build()).build();
	}

	@Bean
	public List<McpAsyncClient> mcpAsyncClients(McpStreamableHttpClientProperties properties) {
		List<McpAsyncClient> clients = new ArrayList<>();
		var connections = properties.getConnections();
		for (var entry : connections.entrySet()) {
			String name = entry.getKey();
			var conn = entry.getValue();
			String url = conn.url();
			log.info("Configuring MCP Client for {} at URL {}", name, url);

			var transport = WebClientStreamableHttpTransport.builder(WebClient.builder()).endpoint(url).build();
			var client = McpClient.async(transport).build();

			clients.add(client);
		}
		return clients;
	}

	@Bean
	public SafeAsyncMcpToolCallbackProvider mcpProvider(List<McpAsyncClient> mcpAsyncClients) {
		return new SafeAsyncMcpToolCallbackProvider(mcpAsyncClients);
	}

	@Bean
	ChatClient chatClient(ChatClient.Builder builder, ObjectProvider<ToolCallback> locals,
			ApplicationEventPublisher eventPublisher) {
		var all = new ArrayList<ToolCallback>();

		// Wrap and register local tools
		locals.orderedStream().forEach(tool -> all.add(new FlowTrackingToolCallback(tool, eventPublisher)));

		// We DO NOT eagerly load remote MCP tools on the base chatClient bean at
		// startup
		// to avoid depending on MCP servers being online.
		// Instead, they are resolved dynamically per-request in OrchestrationService.

		return builder.defaultAdvisors(rotatingMemoryAdvisor())
				.defaultTools(tools -> tools.callbacks(all.toArray(new ToolCallback[0]))).build();
	}

	@Slf4j
	public static class SafeAsyncMcpToolCallbackProvider implements ToolCallbackProvider, DisposableBean {

		private final List<McpAsyncClient> mcpClients;
		private final java.util.concurrent.ScheduledExecutorService scheduler;
		private final java.util.Set<McpAsyncClient> initializingClients = java.util.concurrent.ConcurrentHashMap
				.newKeySet();
		private volatile ToolCallback[] cachedCallbacks = null;

		public SafeAsyncMcpToolCallbackProvider(List<McpAsyncClient> mcpClients) {
			this.mcpClients = mcpClients;
			this.scheduler = java.util.concurrent.Executors.newSingleThreadScheduledExecutor(runnable -> {
				Thread thread = new Thread(runnable, "mcp-client-initializer");
				thread.setDaemon(true);
				return thread;
			});
			// Run immediately and check every 10 seconds
			this.scheduler.scheduleWithFixedDelay(this::checkAndInitializeClients, 0, 10,
					java.util.concurrent.TimeUnit.SECONDS);
		}

		private void checkAndInitializeClients() {
			for (McpAsyncClient client : mcpClients) {
				if (!client.isInitialized()) {
					if (initializingClients.add(client)) {
						log.info("Background thread: Attempting to lazy initialize MCP client...");
						client.initialize().subscribe(v -> {
							log.info("Background thread: Successfully lazy initialized MCP client connection");
							initializingClients.remove(client);
							synchronized (this) {
								cachedCallbacks = null;
							}
						}, e -> {
							log.warn("Background thread: Failed to lazy initialize MCP client connection: {}",
									e.getMessage());
							initializingClients.remove(client);
						});
					}
				}
			}
		}

		@Override
		public ToolCallback[] getToolCallbacks() {
			if (cachedCallbacks != null) {
				return cachedCallbacks;
			}
			synchronized (this) {
				if (cachedCallbacks != null) {
					return cachedCallbacks;
				}
				List<McpAsyncClient> initializedClients = new ArrayList<>();
				for (McpAsyncClient client : mcpClients) {
					if (client.isInitialized()) {
						initializedClients.add(client);
					}
				}
				if (initializedClients.isEmpty()) {
					return new ToolCallback[0];
				}
				try {
					AsyncMcpToolCallbackProvider provider = new AsyncMcpToolCallbackProvider(initializedClients);
					cachedCallbacks = provider.getToolCallbacks();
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
