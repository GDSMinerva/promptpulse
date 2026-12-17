package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Locale;

@Service
public class AiAssistantService {

    private final ChatClient chatClient;
    private final ToolCallbackProvider toolCallbackProvider;

    public AiAssistantService(ChatClient.Builder builder,
                              SessionService sessionService,
                              ToolCallbackProvider toolCallbackProvider) {
        this.toolCallbackProvider = toolCallbackProvider;
        this.chatClient = builder
            .defaultSystem("""
                You are the PromptPulse assistant for NovaStack.
                Use the conversation history to answer follow-up questions. If the user
                shares their name, you may use it and recall it within this conversation.
                Do not refuse to use a name just because it is personal information.
                For token usage questions, use the available tool and never invent figures.
                """)
            .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
            .build();
    }

    public String ask(String question, String conversationId) {
        var prompt = chatClient.prompt()
            .user(question)
            .advisors(SessionAdvisors.session(conversationId));
        if (isTokenUsageQuestion(question)) {
            prompt = prompt.toolCallbacks(toolCallbackProvider);
        }
        return prompt.call().content();
    }

    public Flux<String> stream(String question, String conversationId) {
        var prompt = chatClient.prompt()
            .user(question)
            .advisors(SessionAdvisors.session(conversationId));
        if (isTokenUsageQuestion(question)) {
            prompt = prompt.toolCallbacks(toolCallbackProvider);
        }
        return prompt.stream().content();
    }

    private boolean isTokenUsageQuestion(String question) {
        String normalized = question.toLowerCase(Locale.ROOT);
        return normalized.matches(".*\\b(tokens?|usage|quota|consumed|consumption|remaining)\\b.*");
    }
}
