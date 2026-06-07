package agents.orchestrator;

import agents.orchestrator.event.*;
import flowsim.framework.event.FlowEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
class FlowSimHandlers {

	@EventListener
	@Async
	public void onInvestigationStarted(InvestigationStartedEvent event) {
		log(event);
	}

	@EventListener
	@Async
	public void onSherlockHolmesTool(SherlockHolmesToolEvent event) {
		log(event);
	}

	@EventListener
	@Async
	public void onDrWatsonTool(DrWatsonToolEvent event) {
		log(event);
	}

	@EventListener
	@Async
	public void onMuseumMarcoTool(MuseumMarcoToolEvent event) {
		log(event);
	}

	@EventListener
	@Async
	public void onMuseumLenaTool(MuseumLenaToolEvent event) {
		log(event);
	}

	@EventListener
	@Async
	public void onMuseumDrVossTool(MuseumDrVossToolEvent event) {
		log(event);
	}

	@EventListener
	@Async
	public void onSecurityGuardTool(SecurityGuardToolEvent event) {
		log(event);
	}

	@EventListener
	@Async
	public void onDeductionCompleted(DeductionCompletedEvent event) {
		log(event);
	}

	@EventListener
	@Async
	public void onThinking(ThinkingEvent event) {
		log(event);
	}

	private static void log(FlowEvent event) {
		log.info("Tool event intercepted: {}={}", event.getClass().getSimpleName(), event.nodeId());
	}
}
