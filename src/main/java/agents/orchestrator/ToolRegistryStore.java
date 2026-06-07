package agents.orchestrator;

import lombok.RequiredArgsConstructor;
import agents.orchestrator.OrchestratorConfig.SafeAsyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class ToolRegistryStore {

	private final Set<String> enabledToolNames = ConcurrentHashMap.newKeySet();
	private final ObjectProvider<ToolCallback> locals;
	private final ObjectProvider<SafeAsyncMcpToolCallbackProvider> mcpProvider;

	public List<ToolCallback> getAllAvailableTools() {
		List<ToolCallback> list = new ArrayList<>(locals.orderedStream().toList());
		SafeAsyncMcpToolCallbackProvider provider = mcpProvider.getIfAvailable();
		if (provider != null) {
			list.addAll(Arrays.asList(provider.getToolCallbacks()));
		}
		return list;
	}

	public synchronized void initializeDefaultEnabledTools() {
		if (enabledToolNames.isEmpty()) {
			for (ToolCallback tool : getAllAvailableTools()) {
				enabledToolNames.add(tool.getToolDefinition().name());
			}
		}
	}

	public Set<String> getEnabledToolNames() {
		initializeDefaultEnabledTools();
		return enabledToolNames;
	}

	public boolean isEnabled(String toolName) {
		return getEnabledToolNames().contains(toolName);
	}

	public void enableTool(String toolName) {
		getEnabledToolNames().add(toolName);
	}

	public void disableTool(String toolName) {
		getEnabledToolNames().remove(toolName);
	}
}
