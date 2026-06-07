package agents.orchestrator;

import flowsim.framework.FlowTopologyProvider;
import flowsim.framework.model.Edge;
import flowsim.framework.model.FlowDefinition;
import flowsim.framework.model.Node;
import flowsim.framework.model.NodeType;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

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
		nodes.add(Node.builder().id("user-input").type(NodeType.MANUAL).label("Agent").operationId("userInput")
				.x(450).y(300).apiUrl("/api/orchestrator").build());

		// 1.2. Thinking Node
		nodes.add(Node.builder().id("thinking").type(NodeType.SYSTEM).label("Thinking (Tool)").operationId("thinking")
				.x(450).y(500).build());

		// 1.2. Thinking Node
		nodes.add(Node.builder().id("memory").type(NodeType.SYSTEM).label("Memory").operationId("memory")
				.x(150).y(500).build());

		// 2. Tool Nodes (Explicitly mapped)
		nodes.add(Node.builder().id("detective_sherlock_holmes").type(NodeType.SYSTEM)
				.label("Detective Sherlock Holmes").operationId("detective_sherlock_holmes").x(800).y(100).build());

		nodes.add(Node.builder().id("investigator_dr_watson").type(NodeType.SYSTEM).label("Investigator Dr. Watson (MCP)")
				.operationId("investigator_dr_watson").x(800).y(220).build());

		nodes.add(Node.builder().id("museum_staff_marco").type(NodeType.SYSTEM).label("Museum Staff Marco (MCP)")
				.operationId("museum_staff_marco").x(800).y(340).build());

		nodes.add(Node.builder().id("museum_staff_lena").type(NodeType.SYSTEM).label("Museum Staff Lena  (MCP)")
				.operationId("museum_staff_lena").x(800).y(460).build());

		nodes.add(Node.builder().id("museum_staff_dr_voss").type(NodeType.SYSTEM).label("Museum Staff Dr. Voss (MCP)")
				.operationId("museum_staff_dr_voss").x(800).y(580).build());

		nodes.add(Node.builder().id("security_system_guard").type(NodeType.SYSTEM).label("Security Guard  (MCP)")
				.operationId("security_system_guard").x(800).y(700).build());

		// Edges from user input to tools
		edges.add(Edge.builder().id("e-1").source("user-input").target("detective_sherlock_holmes").build());
		edges.add(Edge.builder().id("e-2").source("user-input").target("investigator_dr_watson").build());
		edges.add(Edge.builder().id("e-3").source("user-input").target("museum_staff_marco").build());
		edges.add(Edge.builder().id("e-4").source("user-input").target("museum_staff_lena").build());
		edges.add(Edge.builder().id("e-5").source("user-input").target("museum_staff_dr_voss").build());
		edges.add(Edge.builder().id("e-6").source("user-input").target("security_system_guard").build());

		// Edges from tools to output
		edges.add(Edge.builder().id("e-7").source("user-input").target("orchestration-output").build());

		// Edges for thinking node
		edges.add(Edge.builder().id("e-8").source("user-input").target("thinking").build());
		edges.add(Edge.builder().id("e-9").source("user-input").target("memory").build());

		// 3. Output Node
		nodes.add(Node.builder().id("orchestration-output").type(NodeType.DATA_PRODUCT).stereotype("<<output>>")
				.label("Deduction Result").x(0).y(300).build());

		return FlowDefinition.builder().nodes(nodes).edges(edges).build();
	}
}
