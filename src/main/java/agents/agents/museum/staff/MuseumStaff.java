package agents.agents.museum.staff;

import agents.YamlPropertySourceFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@PropertySource(value = "classpath:museum-missing-artifact-case/narrative.yml", factory = YamlPropertySourceFactory.class)
@Slf4j
public class MuseumStaff {

	// When the MCP server starts it exposes Tools that will depend on the
	// ChatClient hence having creating cyclic
	// dependency.
	private final ObjectProvider<ChatClient> chat;
	private final String marcoPersona;
	private final String lenaPersona;
	private final String vossPersona;

	public MuseumStaff(ObjectProvider<ChatClient> chat, @Value("${personas.marco}") String marcoPersona,
			@Value("${personas.lena}") String lenaPersona, @Value("${personas.dr-voss}") String vossPersona) {
		this.chat = chat;
		this.marcoPersona = marcoPersona;
		this.lenaPersona = lenaPersona;
		this.vossPersona = vossPersona;
	}

	@McpTool(name = "museum_staff_marco", description = "Marco museum staff answers to interrogatory questions, Operations Manager.")
	public Mono<String> marcoAnswer(@McpToolParam(description = "question or prompt") String question,
			@McpToolParam(description = "conversation id") String conversationId) {
		String activeConversationId = (conversationId == null || conversationId.isBlank())
				? "default-session"
				: conversationId;
		log.info("Question: {}/{}", question, activeConversationId);
		return Mono.fromSupplier(() -> {
			String answer = chat.getObject().prompt().system(marcoPersona).user(question)
					.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, activeConversationId + ".marco")).call()
					.content();
			log.info("Answer: {}", answer);
			return answer;
		}).subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic());
	}

	@McpTool(name = "museum_staff_lena", description = "Lena museum staff answers to interrogatory questions, Front Hall Supervisor.")
	public Flux<String> lenaAnswer(@McpToolParam(description = "question or prompt") String question,
			@McpToolParam(description = "conversation id") String conversationId) {
		String activeConversationId = (conversationId == null || conversationId.isBlank())
				? "default-session"
				: conversationId;
		return chat.getObject().prompt().system(lenaPersona).user(question)
				.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, activeConversationId + ".lena")).stream().content();
	}

	@McpTool(name = "museum_staff_dr_voss", description = "Dr. Heinrich Voss museum staff answers to interrogatory questions, Conservator of Antiquities..")
	public Flux<String> vossAnswer(@McpToolParam(description = "question or prompt") String question,
			@McpToolParam(description = "conversation id") String conversationId) {
		String activeConversationId = (conversationId == null || conversationId.isBlank())
				? "default-session"
				: conversationId;
		return chat.getObject().prompt().system(vossPersona).user(question)
				.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, activeConversationId + ".voss")).stream().content();
	}
}
