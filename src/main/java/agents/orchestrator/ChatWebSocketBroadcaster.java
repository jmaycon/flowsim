package agents.orchestrator;

import agents.model.AiMessageEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class ChatWebSocketBroadcaster {

	private final SimpMessagingTemplate messagingTemplate;

	@EventListener
	public void handleAiMessageEvent(AiMessageEvent event) {
		log.debug("Broadcasting AI message event token: {}", event.text());
		messagingTemplate.convertAndSend("/topic/chat-responses",
				(Object) Map.of("text", event.text(), "done", event.done()));
	}
}
