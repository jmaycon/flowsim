package edu.jmaycon.flowsim.framework.service;

import edu.jmaycon.flowsim.framework.model.DisplayType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class WebSocketService {

	private final SimpMessagingTemplate messagingTemplate;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class SimulationEvent {
		private String type; // ACTION_RESULT, NODE_STATE
		private String source;
		private String sourceLabel;
		private NextAction next;
		private String status;
		private Object result;
		private DisplayType displayType;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class NextAction {
		private String nodeId;
	}

	public void broadcastActionResult(String sourceNodeId, String sourceLabel, String nextNodeId, String status,
			Object result) {
		broadcastActionResult(sourceNodeId, sourceLabel, nextNodeId, status, result, null);
	}

	public void broadcastActionResult(String sourceNodeId, String sourceLabel, String nextNodeId, String status,
			Object result, DisplayType displayType) {
		if (displayType == null) {
			displayType = determineDisplayType(result);
		}

		SimulationEvent event = SimulationEvent.builder().type("ACTION_RESULT").source(sourceNodeId)
				.sourceLabel(sourceLabel).next(nextNodeId != null ? new NextAction(nextNodeId) : null).status(status)
				.result(result).displayType(displayType).build();

		log.info("Broadcasting action result: {}", event);
		messagingTemplate.convertAndSend("/topic/flow-updates", event);
	}

	public void broadcastNodeStateChange(String nodeId, String status) {
		SimulationEvent event = SimulationEvent.builder().type("NODE_STATE").source(nodeId).status(status).build();

		log.info("Broadcasting node state change: {}", event);
		messagingTemplate.convertAndSend("/topic/flow-updates", event);
	}

	private DisplayType determineDisplayType(Object result) {
		if (result instanceof List || result instanceof Map) {
			return DisplayType.TABLE;
		}
		if (result != null && result.toString().contains("ERROR")) {
			return DisplayType.ERROR;
		}
		// Check for ErrorResponse record (using reflection or specific check if
		// available)
		if (result != null && result.getClass().getSimpleName().equals("ErrorResponse")) {
			return DisplayType.ERROR;
		}
		return DisplayType.INFO;
	}
}
