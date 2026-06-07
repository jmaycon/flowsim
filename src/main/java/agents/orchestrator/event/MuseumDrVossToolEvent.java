package agents.orchestrator.event;

import flowsim.framework.event.FlowEvent;

import java.util.List;
import java.util.Map;

import static flowsim.framework.engine.ProcessingUtils.convertToResultMap;

public record MuseumDrVossToolEvent(String result) implements FlowEvent {

	@Override
	public String nodeId() {
		return "museum_staff_dr_voss";
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return convertToResultMap(result != null ? result : "Executed Museum Staff Dr. Voss Tool");
	}
}
