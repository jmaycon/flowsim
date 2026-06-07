package agents.orchestrator.event;

import flowsim.framework.event.FlowEvent;
import lombok.Builder;

import java.util.List;
import java.util.Map;

import static flowsim.framework.engine.ProcessingUtils.convertToResultMap;

@Builder
public record ThinkingEvent(String text) implements FlowEvent {

	@Override
	public String nodeId() {
		return "thinking";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return convertToResultMap(text != null ? text : "Thinking...");
	}
}
