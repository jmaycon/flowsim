package agents.orchestrator;

import agents.model.AiMessageEvent;
import agents.orchestrator.OrchestratorConfig.SafeAsyncMcpToolCallbackProvider;
import agents.orchestrator.event.DeductionCompletedEvent;
import agents.orchestrator.event.InvestigationStartedEvent;
import agents.orchestrator.event.ThinkingEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;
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
	private final ObjectProvider<SafeAsyncMcpToolCallbackProvider> mcpProvider;

	public String getPromptDefinition() {
		return getPromptAndTools().sysPrompt();
	}

	@Async
	public void process(InvestigationRequest request) {
		log.info("Starting investigation process for: {}", request);

		// 1. Publish start of manual intake using Domain Event
		eventPublisher.publishEvent(new InvestigationStartedEvent(request.question()));

		var promptAndTools = getPromptAndTools();

		var start = Instant.now();
		var deadline = start.plus(Duration.ofMinutes(3));
		var finalResult = new StringBuilder();
		var finished = new AtomicBoolean(false);
		var firstTurn = true;

		// Mutate the client to include the local output_tool bean and only enabled
		// tools
		var chatClientWithOutput = this.chatClient.mutate().defaultTools(tools -> tools
				.callbacks(promptAndTools.tools.toArray(new ToolCallback[0])).instances(new OutputTool(eventPublisher)))
				.build();

		String activeConversationId = (request.conversationId() == null || request.conversationId().isBlank())
				? "default-session"
				: request.conversationId();

		boolean timeout = false;
		do {
			var turnDone = new AtomicBoolean(false);
			var remaining = Duration.between(Instant.now(), deadline);
			if (!remaining.isNegative() && !remaining.isZero()) {
				Flux<String> stream = (firstTurn
						? chatClientWithOutput.prompt().system(promptAndTools.sysPrompt).user(request.question())
						: chatClientWithOutput.prompt().user("continue you only have " + Duration.between(Instant.now(), deadline).toSeconds() + " seconds"))
						.advisors(advisor -> advisor.param("chat_memory_conversation_id", activeConversationId))
						.stream().content().doOnNext(chunk -> {

							eventPublisher.publishEvent(new AiMessageEvent(this, chunk, false));

							if (chunk.contains(CLOSED) || chunk.contains(UNSOLVED)) {
								finalResult.append(chunk);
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
		} while (!finished.get() || !(timeout = Instant.now().isBefore(deadline)));

		String outcome = finalResult.toString();
		if (timeout) {
			outcome += "The verification was not able to complete in" + deadline;
		}
		log.info("Investigation finished with result: {}", outcome);

		// 3. Publish completion event for the output node using Domain Event
		eventPublisher.publishEvent(new DeductionCompletedEvent(outcome));
	}

	@RequiredArgsConstructor
	public static class OutputTool {
		private final ApplicationEventPublisher eventPublisher;

		@Tool(name = "output_tool", description = "Use this tool to communicate feedback or intermediate steps or responses you have obtained.")
		public void answer(@ToolParam(description = "Text human readable") String text) {
			log.info("Orchestrator output tool feedback: {}", text);
			eventPublisher.publishEvent(new AiMessageEvent(this, "\n[Feedback] " + text + "\n", false));
			eventPublisher.publishEvent(new ThinkingEvent(text));
		}
	}

	private PromptAndTools getPromptAndTools() {
		// Prepare the system instructions and only include enabled tools in
		// description
		List<ToolCallback> enabledTools = new ArrayList<>();
		locals.orderedStream().filter(t -> toolRegistryStore.isEnabled(t.getToolDefinition().name()))
				.forEach(t -> enabledTools.add(new FlowTrackingToolCallback(t, eventPublisher)));

		SafeAsyncMcpToolCallbackProvider provider = mcpProvider.getIfAvailable();
		if (provider != null) {
			Arrays.stream(provider.getToolCallbacks())
					.filter(t -> toolRegistryStore.isEnabled(t.getToolDefinition().name()))
					.forEach(t -> enabledTools.add(new FlowTrackingToolCallback(t, eventPublisher)));
		}

		Map<String, String> toolsMap = enabledTools.stream()
				.collect(Collectors.toMap(k -> k.getToolDefinition().name(), v -> {
					v.getToolDefinition().description();
					return v.getToolDefinition().description();
				}));

		final String sysPrompt = """
				# Objective
				You are a specialized autonomous orchestrator agent capable of performing any assigned task.
				Conduct all reasoning and communication in a natural, human-readable way.

				# Tools you must use
				{TOOLS}

				# Instructions
				1. ALWAYS Announce your **initial hypothesis or plan** using `output_tool`.
				3. Report intermediate results and their meaning using `output_tool`.
				4. Update your plan based on new evidence using `output_tool`.
				5. Iterate autonomously until you reach a final conclusion.
				6. Summarize findings and outcome in human-readable form before finalizing.
				8. Never make information out of thin air, rely on tools and resources provided if not enough information say you don't know.

				# Output Format
                All communication must use output_tool: <message>

                # Completion Rules
				- If solved: {CLOSED}
				- If unsolved: {UNSOLVED}
				- followed by 30 words sentence that summarizes the outcome.
				- Example
					- {CLOSED}: It was confirmed that John was ont present at the room.
				""".replace("{TOOLS}", String.join("\n - ", toolsMap.keySet()))
				.replace("{CLOSED}", CLOSED)
				.replace("{UNSOLVED}", UNSOLVED);
		return new PromptAndTools(enabledTools, sysPrompt);
	}

	private record PromptAndTools(List<ToolCallback> tools, String sysPrompt) {
	}
}
