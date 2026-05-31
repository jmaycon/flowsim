package edu.jmaycon.flowsim.framework.service;

import edu.jmaycon.flowsim.app.product.FlowTopology;
import edu.jmaycon.flowsim.framework.model.DisplayType;
import edu.jmaycon.flowsim.framework.event.FlowEvent;
import edu.jmaycon.flowsim.framework.event.ManualActionResultEvent;
import edu.jmaycon.flowsim.framework.event.SystemActionCompletedEvent;
import edu.jmaycon.flowsim.framework.event.SystemActionStartedEvent;
import edu.jmaycon.flowsim.framework.model.Edge;
import edu.jmaycon.flowsim.framework.model.Node;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class FlowEventListener {

	private final WebSocketService webSocketService;
	private final FlowTopology flowTopology;

	@EventListener
	public void handleStartEvent(FlowEvent.StartEvent start) {
		var event = start.started();
		log.info("Framework reactive start tracking: Processing FlowEvent for node {}", event.nodeId());
		webSocketService.broadcastNodeStateChange(event.nodeId(), "STARTED");
	}

	@EventListener
	public void handleEndEvent(FlowEvent.EndEvent end) {
		var event = end.started();
		String label = getNodeLabel(event.nodeId());
		String nextNodeId = resolveNextNode(event.nodeId());
		webSocketService.broadcastActionResult(event.nodeId(), label, nextNodeId, "COMPLETED", event.resultMap());
	}

	@EventListener
	public void handleErrorEvent(FlowEvent.ErrorEvent error) {
		var event = error.started();
		String label = getNodeLabel(event.nodeId());

		Map<String, String> errorMap = new LinkedHashMap<>();
		errorMap.put("Method", error.methodName());
		errorMap.put("Error", error.message());

		webSocketService.broadcastNodeStateChange(event.nodeId(), "ERROR");
		webSocketService.broadcastActionResult(event.nodeId(), label, null, "ERROR", List.of(errorMap),
				DisplayType.ERROR);
	}

	@EventListener
	public void handleManualActionResult(ManualActionResultEvent event) {
		// Manual actions are special start points
		String label = getNodeLabel(event.nodeId());
		webSocketService.broadcastActionResult(event.nodeId(), label, event.nextNodeId(), "COMPLETED",
				event.resultMap());
	}

	@EventListener
	public void handleSystemActionStarted(SystemActionStartedEvent event) {
		webSocketService.broadcastNodeStateChange(event.nodeId(), "STARTED");
	}

	@EventListener
	public void handleSystemActionCompleted(SystemActionCompletedEvent event) {
		String label = getNodeLabel(event.nodeId());
		webSocketService.broadcastActionResult(event.nodeId(), label, event.nextNodeId(), "COMPLETED",
				event.resultMap());
	}

	private String getNodeLabel(String nodeId) {
		return flowTopology.getFlowDefinition().getNodes().stream().filter(n -> n.getId().equals(nodeId))
				.map(Node::getLabel).findFirst().orElse(nodeId);
	}

	private String resolveNextNode(String currentNodeId) {
		return flowTopology.getFlowDefinition().getEdges().stream().filter(e -> e.getSource().equals(currentNodeId))
				.map(Edge::getTarget).findFirst().orElse(null);
	}
}
