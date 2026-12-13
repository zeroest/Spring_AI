package me.zeroest.spring_ai.ch4.service;

import me.zeroest.spring_ai.ch4.jev.JevClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import reactor.core.publisher.Flux;

import java.util.Map;

@Service
public class InMemoryChatService implements MemoryChatService {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;
    private final JevClient jevClient;

    public InMemoryChatService(
            @Qualifier("memoryChatClient")
            ChatClient chatClient,
            ChatMemory chatMemory,
            JevClient jevClient
    ) {
        this.chatClient = chatClient;
        this.chatMemory = chatMemory;
        this.jevClient = jevClient;
    }

    @Override
    public String chat(String conversationId, String message) {
        if (wantsReset(message)) {
            chatMemory.clear(conversationId);
            return "대화 기록을 초기화했습니다. 새로 시작해 볼까요?";
        }

        return chatClient.prompt()
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }

    @Override
    public Flux<String> chatStream(String conversationId, String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content();
    }

    /** Jev noul: 사용자가 대화 초기화를 요청하는가? (0.8 이상일 때만 실행) */
    private boolean wantsReset(String message) {
        if (!jevClient.enabled()) {
            return false;
        }
        try {
            JevClient.Decision d = jevClient.decide(message, Map.of(
                            "reset", Map.of("type", "noul",
                                    "instructions", "사용자가 지금까지의 대화를 잊고 새로 시작하자고 요청하는가?")))
                    .get("reset");
            return d.noul() >= 0.8;
        } catch (RestClientException e) {
            return false; // Jev 장애가 대화를 막지 않도록
        }
    }

}
