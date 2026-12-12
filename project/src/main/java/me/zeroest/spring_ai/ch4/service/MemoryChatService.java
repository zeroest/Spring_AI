package me.zeroest.spring_ai.ch4.service;

import reactor.core.publisher.Flux;

public interface MemoryChatService {

    String chat(String conversationId, String message);

    Flux<String> chatStream(String conversationId, String message);

}
