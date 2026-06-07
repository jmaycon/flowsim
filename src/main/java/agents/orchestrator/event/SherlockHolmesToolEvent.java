package agents.orchestrator.event;

import flowsim.framework.event.FlowEvent;

import java.util.List;
import java.util.Map;

import static flowsim.framework.engine.ProcessingUtils.convertToResultMap;

public record SherlockHolmesToolEvent(String result) implements FlowEvent {

	@Override
	public String nodeId() {
		return "detective_sherlock_holmes";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return convertToResultMap(result != null ? result : "Executed Sherlock Holmes Tool");
	}
}
