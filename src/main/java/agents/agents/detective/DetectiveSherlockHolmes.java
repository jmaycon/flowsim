package agents.agents.detective;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
class DetectiveSherlockHolmes {

	private final ClassPathResource persona;

	// When the MCP server starts it exposes Tools that will depend on the
	// ChatClient hence having creating cyclic
	// dependency.
	private final ObjectProvider<ChatClient> chat;

	public DetectiveSherlockHolmes(@Value("museum-missing-artifact-case/sherlock-profile.md") ClassPathResource persona,
			ObjectProvider<ChatClient> chat) {
		this.persona = persona;
		this.chat = chat;
	}

	@McpTool(name = "detective_sherlock_holmes", description = "Correlates findings from all sources, including Dr. Watson, and provides the final deduction.")
	public Mono<String> answer(
			@McpToolParam(description = "investigation summary, collected evidence, or new lead") String question,
			@McpToolParam(description = "conversation id") String conversationId) {
		String activeConversationId = (conversationId == null || conversationId.isBlank())
				? "default-session"
				: conversationId;
		log.info("question={}, conversation-id={}", question, activeConversationId);
		return Mono
				.fromSupplier(() -> chat.getObject().prompt().system(persona).user(question)
						.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, activeConversationId)).call().content())
				.subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic());
	}
}
