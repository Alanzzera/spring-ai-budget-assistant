package dio.springai.adapter.out.ai;

import dio.springai.domain.port.out.FinancialAssistantPort;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class ChatClientAssistantAdapter implements FinancialAssistantPort {

    private final ChatClient chatClient;

    public ChatClientAssistantAdapter(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String ask(String userMessage) {
        return chatClient.prompt()
                .user(userMessage)
                .call()
                .content();
    }
}
