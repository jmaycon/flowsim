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

	@Override
	public FlowDefinition getFlowDefinition() {
		List<Node> nodes = new ArrayList<>();
		List<Edge> edges = new ArrayList<>();

		// 1. User Input Node
		nodes.add(Node.builder().id("user-input").type(NodeType.MANUAL).label("User Input").operationId("userInput")
				.x(100).y(300).apiUrl("/api/orchestrator").build());

		// 1.5. Thinking Node
		nodes.add(Node.builder().id("thinking").type(NodeType.SYSTEM).label("Thinking").operationId("thinking").x(100)
				.y(100).build());

		// 2. Tool Nodes (Explicitly mapped)
		nodes.add(Node.builder().id("detective_sherlock_holmes").type(NodeType.SYSTEM)
				.label("Detective Sherlock Holmes").operationId("detective_sherlock_holmes").x(450).y(100).build());

		nodes.add(Node.builder().id("investigator_dr_watson").type(NodeType.SYSTEM).label("Investigator Dr. Watson")
				.operationId("investigator_dr_watson").x(450).y(220).build());

		nodes.add(Node.builder().id("museum_staff_marco").type(NodeType.SYSTEM).label("Museum Staff Marco")
				.operationId("museum_staff_marco").x(450).y(340).build());

		nodes.add(Node.builder().id("museum_staff_lena").type(NodeType.SYSTEM).label("Museum Staff Lena")
				.operationId("museum_staff_lena").x(450).y(460).build());

		nodes.add(Node.builder().id("museum_staff_dr_voss").type(NodeType.SYSTEM).label("Museum Staff Dr. Voss")
				.operationId("museum_staff_dr_voss").x(450).y(580).build());

		nodes.add(Node.builder().id("security_system_guard").type(NodeType.SYSTEM).label("Security Guard")
				.operationId("security_system_guard").x(450).y(700).build());

		// Edges from user input to tools
		edges.add(Edge.builder().id("e-1").source("user-input").target("detective_sherlock_holmes").build());
		edges.add(Edge.builder().id("e-2").source("user-input").target("investigator_dr_watson").build());
		edges.add(Edge.builder().id("e-3").source("user-input").target("museum_staff_marco").build());
		edges.add(Edge.builder().id("e-4").source("user-input").target("museum_staff_lena").build());
		edges.add(Edge.builder().id("e-5").source("user-input").target("museum_staff_dr_voss").build());
		edges.add(Edge.builder().id("e-6").source("user-input").target("security_system_guard").build());

		// Edges from tools to output
		edges.add(Edge.builder().id("e-7").source("detective_sherlock_holmes").target("orchestration-output").build());
		edges.add(Edge.builder().id("e-8").source("investigator_dr_watson").target("orchestration-output").build());
		edges.add(Edge.builder().id("e-9").source("museum_staff_marco").target("orchestration-output").build());
		edges.add(Edge.builder().id("e-10").source("museum_staff_lena").target("orchestration-output").build());
		edges.add(Edge.builder().id("e-11").source("museum_staff_dr_voss").target("orchestration-output").build());
		edges.add(Edge.builder().id("e-12").source("security_system_guard").target("orchestration-output").build());

		// Edges for thinking node
		edges.add(Edge.builder().id("e-13").source("user-input").target("thinking").build());

		// 3. Output Node
		nodes.add(Node.builder().id("orchestration-output").type(NodeType.DATA_PRODUCT).stereotype("<<output>>")
				.label("Deduction Result").x(800).y(300).build());

		return FlowDefinition.builder().nodes(nodes).edges(edges).build();
	}
}
