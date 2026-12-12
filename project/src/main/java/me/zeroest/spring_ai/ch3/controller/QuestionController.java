package me.zeroest.spring_ai.ch3.controller;

import me.zeroest.spring_ai.ch3.model.Answer;
import me.zeroest.spring_ai.ch3.model.Question;
import me.zeroest.spring_ai.ch3.service.LlmService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QuestionController {

    private final LlmService llmService;

    public QuestionController(LlmService llmService) {
        this.llmService = llmService;
    }

    @PostMapping("/ask")
    public Answer askQuestion(@RequestBody Question question) {
        return llmService.getAnswer(question);
    }
}
