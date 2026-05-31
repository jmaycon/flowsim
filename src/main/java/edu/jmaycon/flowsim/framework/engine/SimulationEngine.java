package edu.jmaycon.flowsim.framework.engine;

import edu.jmaycon.flowsim.framework.event.ManualActionResultEvent;
import edu.jmaycon.flowsim.framework.event.SystemActionCompletedEvent;
import edu.jmaycon.flowsim.framework.exception.FlowTransitionException;
import edu.jmaycon.flowsim.framework.model.Edge;
import edu.jmaycon.flowsim.framework.model.FlowDefinition;
import edu.jmaycon.flowsim.framework.model.Node;
import edu.jmaycon.flowsim.framework.model.NodeType;
import edu.jmaycon.flowsim.app.product.FlowTopology;
import edu.jmaycon.flowsim.framework.service.FlowInvoker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
@EnableAsync
public class SimulationEngine {

	private final FlowTopology flowTopology;
	private final FlowInvoker invoker;

	@EventListener
	@Async
	public void onManualActionResult(ManualActionResultEvent event) {
		log.info("Manual action result received for node: {}. Target next node: {}", event.nodeId(),
				event.nextNodeId());

		Node currentNode = findNode(event.nodeId());
		Node nextNode = findNode(event.nextNodeId());

		// SPECIAL RULE: Data Products handle their own downstream triggers via domain
		// events
		if ((currentNode != null && NodeType.DATA_PRODUCT.equals(currentNode.getType()))
				|| (nextNode != null && NodeType.DATA_PRODUCT.equals(nextNode.getType()))) {
			log.info(
					"Manual action involves a Data Product (Current: {}, Next: {}). Automatic progression paused; waiting for domain events.",
					event.nodeId(), event.nextNodeId());
			return;
		}

		validateTransition(event.nodeId(), event.nextNodeId());
		// Manual triggers for standard components follow the graph directly
		invoker.invokeComponent(event.nextNodeId(), event.resultMap());
	}

	@EventListener
	@Async
	public void onSystemActionCompleted(SystemActionCompletedEvent event) {
		log.info("System action completed for node: {}. Target next node: {}", event.nodeId(), event.nextNodeId());

		if (event.nextNodeId() != null) {
			Node currentNode = findNode(event.nodeId());

			// SPECIAL RULE: Data Products handle their own downstream triggers via domain
			// events
			if (currentNode != null && NodeType.DATA_PRODUCT.equals(currentNode.getType())) {
				log.info("Node {} is a Data Product. Automatic progression paused; waiting for domain events.",
						event.nodeId());
				return;
			}

			validateTransition(event.nodeId(), event.nextNodeId());
			// Standard system nodes continue to the next one automatically
			invoker.invokeComponent(event.nextNodeId(), event.resultMap());
		}
	}

	private void validateTransition(String sourceId, String targetId) {
		FlowDefinition flow = flowTopology.getFlowDefinition();
		boolean edgeExists = flow.getEdges().stream()
				.anyMatch(e -> e.getSource().equals(sourceId) && e.getTarget().equals(targetId));

		if (!edgeExists) {
			log.error("INVALID TRANSITION: No edge defined from {} to {}", sourceId, targetId);
			throw new FlowTransitionException("Transition from " + sourceId + " to " + targetId + " is not allowed.");
		}
	}

	private Node findNode(String id) {
		return flowTopology.getFlowDefinition().getNodes().stream().filter(n -> n.getId().equals(id)).findFirst()
				.orElse(null);
	}
}
