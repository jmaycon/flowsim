package agents.orchestrator;

import agents.model.AiMessageEvent;
import agents.orchestrator.event.DeductionCompletedEvent;
import agents.orchestrator.event.DrWatsonToolEvent;
import agents.orchestrator.event.InvestigationStartedEvent;
import agents.orchestrator.event.MuseumDrVossToolEvent;
import agents.orchestrator.event.MuseumLenaToolEvent;
import agents.orchestrator.event.MuseumMarcoToolEvent;
import agents.orchestrator.event.SecurityGuardToolEvent;
import agents.orchestrator.event.SherlockHolmesToolEvent;
import agents.orchestrator.event.ToolExecutionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.AsyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrchestrationService {

	private static final String CLOSED = "CASE_CLOSED";
	private static final String UNSOLVED = "CASE_UNSOLVED";

	private final ChatClient chatClient;
	private final ApplicationEventPublisher eventPublisher;
	private final ToolRegistryStore toolRegistryStore;
	private final ObjectProvider<ToolCallback> locals;
	private final ObjectProvider<AsyncMcpToolCallbackProvider> mcpProvider;

	public String getPromptDefinition() {
		return """
				# Objective
				You are a specialized autonomous orchestrator agent capable of performing any assigned task.
				Conduct all reasoning and communication in a natural, human-readable way.

				# Instructions
				1. ALWAYS Announce your **initial hypothesis or plan** using `output_tool`.
				3. Report intermediate results and their meaning using `output_tool`.
				4. Update your plan based on new evidence using `output_tool`.
				5. Iterate autonomously until you reach a final conclusion OR 3 minutes has passed.
				6. Summarize findings and outcome in human-readable form before finalizing.

				# Output Format
				All communication must use output_tool: <message>

				# Completion Rules
				- If solved: CASE_CLOSED
				- If unsolved: CASE_UNSOLVED
				""";
	}

	@Async
	public void process(InvestigationRequest request) {
		log.info("Starting investigation process for: {}", request);

		// 1. Publish start of manual intake using Domain Event
		eventPublisher.publishEvent(new InvestigationStartedEvent(request.question()));

		// 2. Prepare the system instructions and only include enabled tools in
		// description
		List<ToolCallback> enabledTools = new ArrayList<>();
		locals.orderedStream().filter(t -> toolRegistryStore.isEnabled(t.getToolDefinition().name()))
				.forEach(t -> enabledTools.add(new FlowTrackingToolCallback(t, eventPublisher)));

		AsyncMcpToolCallbackProvider provider = mcpProvider.getIfAvailable();
		if (provider != null) {
			Arrays.stream(provider.getToolCallbacks())
					.filter(t -> toolRegistryStore.isEnabled(t.getToolDefinition().name()))
					.forEach(t -> enabledTools.add(new FlowTrackingToolCallback(t, eventPublisher)));
		}

		Map<String, String> toolsMap = enabledTools.stream().collect(Collectors.toMap(k -> k.getToolDefinition().name(),
				v -> v.getToolDefinition().description() != null ? v.getToolDefinition().description() : ""));

		final String sysPrompt = """
				# Objective
				You are a specialized autonomous orchestrator agent capable of performing any assigned task.
				Conduct all reasoning and communication in a natural, human-readable way.

				# Tools you must use
				%s

				# Instructions
				1. ALWAYS Announce your **initial hypothesis or plan** using `output_tool`.
				3. Report intermediate results and their meaning using `output_tool`.
				4. Update your plan based on new evidence using `output_tool`.
				5. Iterate autonomously until you reach a final conclusion OR 3 minutes has passed.
				6. Summarize findings and outcome in human-readable form before finalizing.

				# Output Format
				All communication must use output_tool: <message>

				# Completion Rules
				- If solved: %s
				- If unsolved: %s
				""".formatted(toolsMap, CLOSED, UNSOLVED);

		var start = Instant.now();
		var deadline = start.plus(Duration.ofMinutes(3));
		var finalResult = new StringBuilder();
		var finished = new AtomicBoolean(false);
		var firstTurn = true;

		// Mutate the client to include the local output_tool bean and only enabled
		// tools
		var chatClientWithOutput = this.chatClient.mutate().defaultTools(tools -> tools
				.callbacks(enabledTools.toArray(new ToolCallback[0])).instances(new OutputTool(eventPublisher)))
				.build();

		String activeConversationId = (request.conversationId() == null || request.conversationId().isBlank())
				? "default-session"
				: request.conversationId();

		do {
			var turnDone = new AtomicBoolean(false);
			var remaining = Duration.between(Instant.now(), deadline);
			if (!remaining.isNegative() && !remaining.isZero()) {
				Flux<String> stream = (firstTurn
						? chatClientWithOutput.prompt().system(sysPrompt).user(request.question())
						: chatClientWithOutput.prompt().user("continue"))
						.advisors(advisor -> advisor.param("chat_memory_conversation_id", activeConversationId))
						.stream().content().doOnNext(chunk -> {
							finalResult.append(chunk);
							eventPublisher.publishEvent(new AiMessageEvent(this, chunk, false));

							var s = finalResult.toString();
							if (s.contains(CLOSED) || s.contains(UNSOLVED)) {
								turnDone.set(true);
								finished.set(true);
							}
						}).takeUntil(__ -> turnDone.get()).take(remaining)
						.doOnComplete(() -> eventPublisher.publishEvent(new AiMessageEvent(this, "", true)))
						.onErrorResume(ex -> {
							eventPublisher.publishEvent(new AiMessageEvent(this, "[error] " + ex.getMessage(), true));
							return Flux.empty();
						});

				stream.blockLast();
				firstTurn = false;
			} else {
				break;
			}
		} while (!finished.get() && Instant.now().isBefore(deadline));

		String outcome = finalResult.toString();
		log.info("Investigation finished with result: {}", outcome);

		// 3. Publish completion event for the output node using Domain Event
		eventPublisher.publishEvent(new DeductionCompletedEvent(outcome));
	}

	@EventListener
	@Async
	public void onInvestigationStarted(InvestigationStartedEvent event) {
		log.info("Flow event intercepted for node: {}", event.nodeId());
	}

	@EventListener
	public void onToolExecution(ToolExecutionEvent event) {
		log.info("Flow event intercepted for node: {}", event.nodeId());
		String res = event.getExecution().get();
		event.setResult(res);

		String toolName = event.getToolName();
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

	@EventListener
	@Async
	public void onSherlockHolmesTool(SherlockHolmesToolEvent event) {
		log.info("Tool event intercepted: {}", event.nodeId());
	}

	@EventListener
	@Async
	public void onDrWatsonTool(DrWatsonToolEvent event) {
		log.info("Tool event intercepted: {}", event.nodeId());
	}

	@EventListener
	@Async
	public void onMuseumMarcoTool(MuseumMarcoToolEvent event) {
		log.info("Tool event intercepted: {}", event.nodeId());
	}

	@EventListener
	@Async
	public void onMuseumLenaTool(MuseumLenaToolEvent event) {
		log.info("Tool event intercepted: {}", event.nodeId());
	}

	@EventListener
	@Async
	public void onMuseumDrVossTool(MuseumDrVossToolEvent event) {
		log.info("Tool event intercepted: {}", event.nodeId());
	}

	@EventListener
	@Async
	public void onSecurityGuardTool(SecurityGuardToolEvent event) {
		log.info("Tool event intercepted: {}", event.nodeId());
	}

	@EventListener
	@Async
	public void onDeductionCompleted(DeductionCompletedEvent event) {
		log.info("Flow event intercepted for node: {}", event.nodeId());
	}

	@RequiredArgsConstructor
	public static class OutputTool {
		private final ApplicationEventPublisher eventPublisher;

		@Tool(name = "output_tool", description = "Use this tool to communicate feedback or intermediate steps or responses you have obtained.")
		public void marcoAnswer(@ToolParam(description = "Text human readable") String text) {
			log.info("Orchestrator output tool feedback: {}", text);
			eventPublisher.publishEvent(new AiMessageEvent(this, "\n[Feedback] " + text + "\n", false));
		}
	}
}
