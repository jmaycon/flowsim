package agents.orchestrator;

import agents.orchestrator.event.ToolExecutionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.context.ApplicationEventPublisher;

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

		// Wrap execution in event
		ToolExecutionEvent event = new ToolExecutionEvent(toolName, () -> delegate.call(toolInput));

		// Publish to execute inside the listener (which is intercepted by the AOP
		// aspect)
		eventPublisher.publishEvent(event);

		return event.getResult();
	}
}
