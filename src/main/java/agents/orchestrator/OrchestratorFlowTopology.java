package agents.orchestrator;

import flowsim.framework.FlowTopologyProvider;
import flowsim.framework.model.Edge;
import flowsim.framework.model.FlowDefinition;
import flowsim.framework.model.Node;
import flowsim.framework.model.NodeType;
import org.springframework.ai.mcp.AsyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Orchestrator implementation of the FlowTopologyProvider. Defines the flow
 * topology dynamically based on available tools.
 */
@Component
@Profile("orchestrator")
public class OrchestratorFlowTopology implements FlowTopologyProvider {

	private final ObjectProvider<ToolCallback> locals;
	private final ObjectProvider<AsyncMcpToolCallbackProvider> mcpProvider;

	public OrchestratorFlowTopology(ObjectProvider<ToolCallback> locals,
			ObjectProvider<AsyncMcpToolCallbackProvider> mcpProvider) {
		this.locals = locals;
		this.mcpProvider = mcpProvider;
	}

	@Override
	public FlowDefinition getFlowDefinition() {
		AtomicInteger edgeCounter = new AtomicInteger(0);

		List<ToolCallback> allTools = new ArrayList<>(locals.orderedStream().toList());
		AsyncMcpToolCallbackProvider provider = mcpProvider.getIfAvailable();
		if (provider != null) {
			allTools.addAll(Arrays.asList(provider.getToolCallbacks()));
		}

		List<Node> nodes = new ArrayList<>();
		List<Edge> edges = new ArrayList<>();

		// 1. Manual Intake Node
		nodes.add(Node.builder().id("orchestration-intake").type(NodeType.MANUAL).label("Orchestration Intake")
				.operationId("orchestrationIntake").x(100).y(300).apiUrl("/api/orchestrator").build());

		// 2. Tool Nodes
		int index = 0;
		for (ToolCallback tool : allTools) {
			String toolName = tool.getToolDefinition().name();
			String toolDesc = tool.getToolDefinition().description();
			int x = 450;
			int y = 100 + (index * 120);

			nodes.add(Node.builder().id(toolName).type(NodeType.SYSTEM)
					.label(toolDesc != null && !toolDesc.isBlank() ? toolDesc : toolName).operationId(toolName).x(x)
					.y(y).build());

			// Edge from intake to tool
			edges.add(Edge.builder().id("e-" + edgeCounter.incrementAndGet()).source("orchestration-intake")
					.target(toolName).build());

			// Edge from tool to output
			edges.add(Edge.builder().id("e-" + edgeCounter.incrementAndGet()).source(toolName)
					.target("orchestration-output").build());

			index++;
		}

		// 3. Output Node
		nodes.add(Node.builder().id("orchestration-output").type(NodeType.DATA_PRODUCT).stereotype("<<data product>>")
				.label("Deduction Result").x(800).y(300).build());

		return FlowDefinition.builder().nodes(nodes).edges(edges).build();
	}
}
