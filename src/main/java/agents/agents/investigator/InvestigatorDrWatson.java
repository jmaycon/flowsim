package agents.agents.investigator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
class InvestigatorDrWatson {

	// When the MCP server starts it exposes Tools that will depend on the
	// ChatClient hence having creating cyclic
	// dependency.
	private final ObjectProvider<ChatClient> chat;
	private final ClassPathResource persona;

	public InvestigatorDrWatson(ObjectProvider<ChatClient> chat,
			@Value("museum-missing-artifact-case/watson-profile.md") ClassPathResource persona) {
		this.chat = chat;
		this.persona = persona;
	}

	@McpTool(name = "investigator_dr_watson", description = "Watson analyzes interrogatory records and proposes possibilities (not conclusions). Streams text.")
	public Mono<String> answer(@McpToolParam(description = "question or request") String question,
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
