package me.zeroest.spring_ai.controller;

import me.zeroest.spring_ai.model.Answer;
import me.zeroest.spring_ai.model.Question;
import me.zeroest.spring_ai.service.LlmService;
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
