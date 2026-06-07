package agents.orchestrator.event;

import flowsim.framework.event.FlowEvent;

import java.util.List;
import java.util.Map;

import static flowsim.framework.engine.ProcessingUtils.convertToResultMap;

public record SecurityGuardToolEvent(String result) implements FlowEvent {

	@Override
	public String nodeId() {
		return "security_system_guard";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return convertToResultMap(result != null ? result : "Executed Security System Guard Tool");
	}
}
