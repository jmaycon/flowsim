package agents.orchestrator;

import agents.orchestrator.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;

@Slf4j
@RequiredArgsConstructor
public class FlowTrackingToolCallback implements ToolCallback {

	private final ToolCallback delegate;
	private final ApplicationEventPublisher eventPublisher;

	@Override
	public ToolDefinition getToolDefinition() {
		return delegate.getToolDefinition();
	}

	@Override
	public String call(String toolInput) {
		String toolName = delegate.getToolDefinition().name();
		log.info("FlowTracking: Tool {} request triggered with input {}", toolName, toolInput);
		publishEvent(toolName, toolInput);

		var res = delegate.call(toolInput);

		publishEvent(toolName, res);

		return res;
	}

	public void publishEvent(String toolName, String res) {
		log.info("Flow event intercepted for node: {}", toolName);
		Object toolEvent = null;
		switch (toolName) {
			case "detective_sherlock_holmes" :
				toolEvent = new SherlockHolmesToolEvent(res);
				break;
			case "investigator_dr_watson" :
				toolEvent = new DrWatsonToolEvent(res);
				break;
			case "museum_staff_marco" :
				toolEvent = new MuseumMarcoToolEvent(res);
				break;
			case "museum_staff_lena" :
				toolEvent = new MuseumLenaToolEvent(res);
				break;
			case "museum_staff_dr_voss" :
				toolEvent = new MuseumDrVossToolEvent(res);
				break;
			case "security_system_guard" :
				toolEvent = new SecurityGuardToolEvent(res);
				break;
			default :
				log.warn("Unknown tool name: {}, no explicit event mapped", toolName);
		}

		if (toolEvent != null) {
			eventPublisher.publishEvent(toolEvent);
		}
	}

}
