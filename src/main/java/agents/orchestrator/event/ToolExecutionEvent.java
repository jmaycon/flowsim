package agents.orchestrator.event;

import flowsim.framework.event.FlowEvent;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static flowsim.framework.engine.ProcessingUtils.convertToResultMap;

@Data
public class ToolExecutionEvent implements FlowEvent {

	private final String toolName;
	private final Supplier<String> execution;
	private String result;

	public ToolExecutionEvent(String toolName, Supplier<String> execution) {
		this.toolName = toolName;
		this.execution = execution;
	}

	@Override
	public String nodeId() {
		return toolName;
	}

	@Override
	public List<Map<String, String>> resultMap() {
		return convertToResultMap(result != null ? result : "Executing tool: " + toolName);
	}
}
