package agents.agents.security;

import agents.YamlPropertySourceFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@PropertySource(value = "classpath:museum-missing-artifact-case/narrative.yml", factory = YamlPropertySourceFactory.class)
class SecurityGuard {

	private final ApplicationContext context;
	private final ClassPathResource persona;
	private final String securityAccessRecords;

	public SecurityGuard(ApplicationContext context,
			@Value("museum-missing-artifact-case/security-guard-profile.md") ClassPathResource persona,
			@Value("${security-system}") String securityAccessRecords) {
		this.context = context;
		this.persona = persona;
		this.securityAccessRecords = securityAccessRecords;
	}

	private final Set<String> conversationHistory = ConcurrentHashMap.newKeySet();

	@McpTool(name = "security_system_guard", description = "Guard answers only from the Security System Access Record. Streams text.")
	public Mono<String> answer(@McpToolParam(description = "question") String question,
			@McpToolParam(description = "conversation id") String conversationId) {

		return Mono.fromCallable(() -> {
			String activeConversationId = (conversationId == null || conversationId.isBlank())
					? "default-session"
					: conversationId;
			log.info("Question: {}/{}", question, activeConversationId);
			boolean firstTurn = conversationHistory.add(activeConversationId);

			var userMsg = firstTurn
					? PromptTemplate.builder().template("""
							# Security System Access Record
							{access_record}

							# Inquiry
							{question}
							""").variables(Map.of("access_record", securityAccessRecords, "question", question)).build()
							.render()
					: question;

			String answer = context.getBean(ChatClient.class).prompt().system(persona).user(userMsg)
					.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, activeConversationId)).call().content();
			log.info("Answer: {}", answer);
			return answer;
		}).subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic());
	}
}
