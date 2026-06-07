package agents.orchestrator.event;

import flowsim.framework.event.FlowEvent;
import lombok.Builder;

import java.util.List;
import java.util.Map;

import static flowsim.framework.engine.ProcessingUtils.convertToResultMap;

@Builder
public record InvestigationStartedEvent(String question) implements FlowEvent {

	@Override
	public String nodeId() {
		return "orchestration-intake";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return convertToResultMap("Initiated investigation request: " + question);
	}
}
