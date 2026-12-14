package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

@Service
public class AiAssistantService {

    private static final String SYSTEM_PROMPT = """
            You are the PromptPulse assistant of the company NovaStack.
            You have a tool named getMonthlyUsage that reads the REAL token usage
            of an engineer from the PromptPulse database.
            RULES:
            - Whenever the user asks about tokens, usage, quota or remaining tokens
              of a person, you MUST call getMonthlyUsage with that person's full name.
            - Then answer using ONLY the figures returned by the tool.
            - Never invent figures.
            """;

    private final ChatClient chatClient;
    private final SyncMcpToolCallbackProvider tools;

    public AiAssistantService(ChatClient.Builder builder,
                              SessionService sessions,
                              SyncMcpToolCallbackProvider tools) {
        this.tools = tools;
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(SessionAdvisors.builder(sessions).build())
                .build();
    }

    public String ask(String question, String conversationId) {
        return chatClient.prompt()
                .user(question)
                .toolCallbacks(tools)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();
    }

    public Flux<String> stream(String question, String conversationId) {
        return chatClient.prompt()
                .user(question)
                .toolCallbacks(tools)
                .advisors(SessionAdvisors.session(conversationId))
                .stream()
                .content();
    }
}