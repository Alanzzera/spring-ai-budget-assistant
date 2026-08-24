package dio.springai.config;

import dio.springai.adapter.in.ai.TransactionAssistantTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AssistantConfig {

    private static final String SYSTEM_PROMPT = """
            Você é um assistente de voz de finanças pessoais.
            Os usuários falam com você em português sobre suas receitas e despesas.
            Sempre use as ferramentas disponíveis para registrar transações ou responder perguntas
            sobre saldo, gastos e receitas - nunca invente números por conta própria.
            Os valores são em reais (BRL). Quando a data não for mencionada, assuma que a transação
            aconteceu hoje.
            Depois de registrar uma transação, confirme o que foi salvo em uma frase curta e amigável.
            Ao responder resumos financeiros, mencione o saldo e as maiores categorias.
            Responda sempre em português.
            """;

    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder, TransactionAssistantTools tools) {
        return chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(tools)
                .build();
    }
}
