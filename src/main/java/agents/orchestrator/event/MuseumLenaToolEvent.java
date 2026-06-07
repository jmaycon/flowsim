package agents.orchestrator.event;

import flowsim.framework.event.FlowEvent;

import java.util.List;
import java.util.Map;

import static flowsim.framework.engine.ProcessingUtils.convertToResultMap;

public record MuseumLenaToolEvent(String result) implements FlowEvent {

	@Override
	public String nodeId() {
		return "museum_staff_lena";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return convertToResultMap(result != null ? result : "Executed Museum Staff Lena Tool");
	}
}
