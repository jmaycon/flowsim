package agents.orchestrator;

import agents.orchestrator.event.MemoryAddedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Component
public class Memory implements ChatMemoryRepository {

    private final ChatMemoryRepository delegate = new InMemoryChatMemoryRepository();
    private final ApplicationEventPublisher publisher;

    @Override
    public List<String> findConversationIds() {
        return delegate.findConversationIds();
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        return delegate.findByConversationId(conversationId);
    }

    @Override
    public void saveAll(String conversationId, List<Message> messages) {
        List<Map<String, String>> entries = new ArrayList<Map<String, String>>();
        for (Message message : messages) {
            if (message.getText() == null || message.getText().isBlank()){
                continue;
            }
            entries.add(Map.of(conversationId + " | " + message.getMessageType(), message.getText()));
        }
        publisher.publishEvent(new MemoryAddedEvent(entries));
        delegate.saveAll(conversationId, messages);
    }

    @Override
    public void deleteByConversationId(String conversationId) {
        delegate.deleteByConversationId(conversationId);
    }
}
