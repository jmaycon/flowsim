package agents.orchestrator.event;

import flowsim.framework.event.FlowEvent;
import lombok.Builder;

import java.util.List;
import java.util.Map;

import static flowsim.framework.engine.ProcessingUtils.convertToResultMap;

@Builder
public record DeductionCompletedEvent(String outcome) implements FlowEvent {

	@Override
	public String nodeId() {
		return "orchestration-output";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return convertToResultMap(outcome != null ? outcome : "Completed deduction");
	}
}
