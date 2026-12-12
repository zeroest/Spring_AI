package me.zeroest.spring_ai.ch3.service;

import lombok.extern.slf4j.Slf4j;
import me.zeroest.spring_ai.ch3.model.Answer;
import me.zeroest.spring_ai.ch3.model.Question;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OpenAiService implements LlmService {

    private final ChatModel chatModel;

    @Value("${spring.ai.openai.chat.model}")
    private String modelName;

    public OpenAiService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public Answer getAnswer(Question question) {
        log.info("Current model name: {}", modelName);
        log.info("Current ChatModel Impl: {}", chatModel.getClass().getName());
        // Current ChatModel Impl: org.springframework.ai.openai.OpenAiChatModel

        PromptTemplate promptTemplate = new PromptTemplate(question.qeustion());
        Prompt prompt = promptTemplate.create();

        ChatResponse response = chatModel.call(prompt);

        return new Answer(response.getResult().getOutput().getText());
    }

}
