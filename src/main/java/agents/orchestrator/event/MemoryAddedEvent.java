package agents.orchestrator.event;

import flowsim.framework.event.FlowEvent;
import lombok.Builder;

import java.util.List;
import java.util.Map;

@Builder
public record MemoryAddedEvent(List<Map<String, String>> values) implements FlowEvent {

	@Override
	public String nodeId() {
		return "memory";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return values;
	}
}
